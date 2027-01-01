package com.white.anita;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.hardware.display.DisplayManager;
import android.os.*;
import android.provider.Settings;
import android.speech.SpeechRecognizer;
import android.view.*;
import android.widget.ImageView;
import android.widget.FrameLayout;
import android.webkit.*;
import android.widget.Toast;

public final class AnitaFloat extends Service implements AnitaVoice.Listener {
    private static final String STOP="com.white.anita.STOP_FLOAT";
    static AnitaFloat active;
    static boolean labVisible;
    private void openNavigation(String text){
        if(closed||labVisible)return;
        if(!TabletActions.openNavigation(this,text))toast("Google Haritalar açılamadı. Uygulamanın yüklü ve etkin olduğundan emin ol.");
    }
    // Karargâh is a controller of the existing service, never a competing microphone owner.
    private long hqOwner;
    static KarargahLiveControl.Phase hqPhase(){
        AnitaFloat a=active;
        if(a==null||a.closed)return KarargahLiveControl.Phase.OFF;
        return KarargahLiveControl.phase(a.liveAllowed,a.live!=null,a.liveStarting,a.livePaused,a.resumePending,
          a.liveSurfaceVisible(),a.busy||a.screenBusy||a.captureHidden,a.motion);
    }
    static boolean hqBegin(){
        AnitaFloat a=active;
        if(a==null||!a.liveAllowed||a.closed||!a.liveSurfaceVisible()||a.busy||a.screenBusy||a.captureHidden)return false;
        if(!a.getSharedPreferences("gemini_settings",MODE_PRIVATE).getBoolean("gemini_on",false)||a.keys==null||!a.keys.hasKey())return false;
        // A closing paused session may still exist; it resumes only after its ended callback.
        if(a.liveStarting||a.resumePending)return true;
        if(a.live!=null){if(a.livePaused)a.resumePending=true;return true;}
        a.beginLive();return a.liveStarting;
    }
    static boolean hqToggleLive(){
        AnitaFloat a=active;if(a==null||a.closed)return false;
        switch(KarargahLiveControl.action(hqPhase())){
         case START:return hqBegin();
         case PAUSE:a.pauseLive();return true;
         case CANCEL:a.stopLive();return true;
         default:return false;
        }
    }
    static boolean hqEnableExisting(boolean research,String selectedModel){
        AnitaFloat a=active;if(a==null||a.closed||!a.liveSurfaceVisible()||a.busy||a.screenBusy)return false;
        if(a.liveAllowed)return hqBegin();
        if(!a.getSharedPreferences("gemini_settings",MODE_PRIVATE).getBoolean("gemini_on",false)||a.keys==null||!a.keys.hasKey())return false;
        a.geminiOn=true;a.liveAllowed=true;a.liveResearch=research;a.liveModel=GeminiLive.savedModel(selectedModel);a.liveFallback=false;
        return hqBegin();
    }
    static boolean stopHqOwned(long token){
        AnitaFloat a=active;
        if(a!=null&&token!=0&&a.hqOwner==token){a.stopSelf();return true;}
        return false;
    }
    static String hqVoiceStatus(){
        AnitaFloat a=active;
        if(a==null||a.closed)return "Yüzen ANITA kapalı";
        if(a.livePaused)return "Live duraklatıldı";
        if(a.liveStarting)return "Live bağlanıyor";
        if(a.live!=null&&a.liveSurfaceVisible())return "Live oturumu açık";
        return a.wakeOn?"Yerel uyandırma hazır":"Dokunarak dinleme";
    }
    static String hqResearchStatus(){AnitaFloat a=active;return a==null||a.closed?"Yüzen mod kapalı":a.liveResearch?"Yüzen modda seçili":"Yüzen modda kapalı";}
    static void inLab(boolean shown){
        labVisible=shown;
        if(active!=null)active.visibility();
    }
    static void updateAvatarPalette(){
        if(active!=null){
            String palette=active.getSharedPreferences("anita_appearance",MODE_PRIVATE).getString("avatarPalette","white");
            active.avatarEvent("palette",palette);
            if(active.still!=null){
                boolean human="human".equals(palette);
                String asset=human?"tul-human.webp":"tul-overlay.webp";
                if(!asset.equals(active.stillAsset)){
                    try(java.io.InputStream source=active.getAssets().open(asset)){active.still.setImageBitmap(BitmapFactory.decodeStream(source));active.stillAsset=asset;}catch(java.io.IOException ignored){}
                }
                if("ruby".equals(palette))active.still.setColorFilter(new ColorMatrixColorFilter(new float[]{.2f,.2f,.65f,0,0,.06f,.06f,.17f,0,0,.06f,.07f,.23f,0,0,0,0,0,1,0}));
                else if("red".equals(palette))active.still.setColorFilter(new ColorMatrixColorFilter(new float[]{.82f,.18f,.22f,0,5, .12f,.34f,.12f,0,2, .15f,.13f,.37f,0,3, 0,0,0,1,0}));
                else active.still.clearColorFilter();
            }
        }
    }
    private static final int ID=47;
    private final Handler main=new Handler(Looper.getMainLooper());
    
    private WindowManager window;
    private WindowManager.LayoutParams lp;
    private FrameLayout avatar;
    private static final class Shown{
        HoloCard card;SearchCard search;WindowManager.LayoutParams lp;long opened;int content;
    }
    private final Shown[] cards=new Shown[CardSlots.LIMIT];
    private long cardsOpened;private int dismissedTurn=-1;private String lastQuestion="";
    private Context overlayContext;
    private WebView animated;
    private ImageView still;
    private String stillAsset="tul-overlay.webp";
    private View indicator;
    private boolean animatedReady;
    private boolean captureHidden;
    private String motion="idle";
    private AnitaVoice voice;
    private AnitaWake wake;
    private WakeHandoff handoff;
    private boolean wakeOn,wakeFailure,wakeReadyOnce,screenBusy;
    private Notification.Builder notificationBuilder;
    private GeminiKeyStore keys;
    private GeminiLive live;
    private boolean liveAllowed,liveStarting,liveResearch,liveFallback,livePaused,resumePending,liveLocalProbe;
    private final LocalCommandCrosscheck crosscheck=new LocalCommandCrosscheck();
    private void showCrosscheck(Long delta){if(delta!=null)toast("Çift tanıma aynı komut · "+(delta>=0?"yerel "+delta:"Live "+(-delta))+" ms önce");}
    private String resumeHandle;
    private String attemptVoice="";
    private boolean localFeedbackSpeech;
    private String liveModel=GeminiLive.MODEL,attemptModel=GeminiLive.MODEL;
    private boolean attemptFallback;
    private long liveDeadline;
    private String commandAfterLive;
    private long liveAddressUntil;
    private int liveGeneration;

    
    private GeminiChat.Model lookModel;
    private boolean reviewBusy;
    private boolean allowSystem,systemOnly,geminiOn,busy,registered,closed;
    private int generation,side,startX,startY,slop;
    private float downX,downY;
    private boolean moved,held;
    private final Runnable permissionCheck=new Runnable(){
        @Override public void run(){
            if(closed)return;
            if(!Settings.canDrawOverlays(AnitaFloat.this)){stopSelf();return;}
            if((live!=null||liveStarting)&&!liveSurfaceVisible())stopLive();
            main.postDelayed(this,6000);
        }
    };
    private final Runnable hold=()->{
        if(!moved&&avatar!=null&&avatar.isShown()){held=true;stopSelf();}
    };
    private final BroadcastReceiver off=new BroadcastReceiver(){
        @Override public void onReceive(Context c,Intent i){if(Intent.ACTION_SCREEN_OFF.equals(i.getAction()))stopSelf();}
    };

    @Override public IBinder onBind(Intent i){return null;}
    static Intent enable(Context c,GeminiChat.Model model,boolean system,boolean gemini,boolean wake,boolean live,boolean research,String liveModel,boolean fallback,boolean probe){
        return new Intent(c,AnitaFloat.class).putExtra("model",model.id).putExtra("system",system).putExtra("gemini",gemini).putExtra("wake",wake).putExtra("live",live).putExtra("research",live&&research).putExtra("liveModel",GeminiLive.savedModel(liveModel)).putExtra("liveFallback",live&&fallback).putExtra("liveLocalProbe",live&&probe);
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null||STOP.equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
        if(active==this)return START_NOT_STICKY;
        hqOwner=intent.getLongExtra("hqOwner",0);
        String stage="Y01";
        wakeOn=intent.getBooleanExtra("wake",false);
        try{
            NotificationManager manager=getSystemService(NotificationManager.class);
            manager.createNotificationChannel(new NotificationChannel("anita_floating","Yüzen ANITA",NotificationManager.IMPORTANCE_LOW));
            PendingIntent stop=PendingIntent.getService(this,0,new Intent(this,AnitaFloat.class).setAction(STOP),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,Lab.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            notificationBuilder=new Notification.Builder(this,"anita_floating")
                .setContentTitle("Yüzen ANITA açık").setContentText(wakeOn?"Anita adı cihazda algılanıyor; kapatmak için basılı tut.":"Mikrofon yalnızca avatara dokununca açılır.")
                .setSmallIcon(R.drawable.mark).setOngoing(true).setContentIntent(open)
                .addAction(new Notification.Action.Builder(null,"Kapat",stop).build());
            Notification notification=notificationBuilder.build();
            if(Build.VERSION.SDK_INT>=29)startForeground(ID,notification,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
            else startForeground(ID,notification);
            if(!Settings.canDrawOverlays(this)||checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
                stopSelf();return START_NOT_STICKY;
            }
            allowSystem=intent.getBooleanExtra("system",false);
            
            geminiOn=intent.getBooleanExtra("gemini",false);
            lookModel=GeminiChat.Model.saved(intent.getStringExtra("model"));
            liveAllowed=geminiOn&&intent.getBooleanExtra("live",false);
            liveResearch=liveAllowed&&intent.getBooleanExtra("research",false);liveLocalProbe=liveAllowed&&intent.getBooleanExtra("liveLocalProbe",false);
            liveModel=GeminiLive.savedModel(intent.getStringExtra("liveModel"));liveFallback=liveAllowed&&intent.getBooleanExtra("liveFallback",false)&&GeminiLive.MODEL.equals(liveModel);
            
            keys=new GeminiKeyStore(this);
            voice=new AnitaVoice(this,this);
            if(wakeOn)configureWake();
            if(Build.VERSION.SDK_INT>=33)registerReceiver(off,new IntentFilter(Intent.ACTION_SCREEN_OFF),Context.RECEIVER_NOT_EXPORTED);
            else registerReceiver(off,new IntentFilter(Intent.ACTION_SCREEN_OFF));
            registered=true;
            stage="Y02";
            makeWindow();
            active=this;
            visibility();
            main.postDelayed(permissionCheck,6000);
            toast("Yüzen ANITA hazır. Ana ekrana dön veya YouTube’u aç.");
        }catch(RuntimeException e){
            android.util.Log.w("AnitaFloat","Floating window setup: "+stage+" ("+e.getClass().getSimpleName()+")");
            toast("Yüzen ANITA açılamadı ("+stage+").");
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private void makeWindow(){
        int type=WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        Context ctx=this;
        if(Build.VERSION.SDK_INT>=30){
            DisplayManager displays=getSystemService(DisplayManager.class);
            Display display=displays.getDisplay(Display.DEFAULT_DISPLAY);
            if(display==null||!display.isValid())throw new IllegalStateException("Display unavailable");
            ctx=createDisplayContext(display).createWindowContext(type,null);
        }
        overlayContext=ctx;
        window=ctx.getSystemService(WindowManager.class);
        avatar=new FrameLayout(ctx){
            @Override public boolean onInterceptTouchEvent(MotionEvent e){return true;}
            @Override protected void onWindowVisibilityChanged(int value){
                super.onWindowVisibilityChanged(value);main.post(()->refreshWake());
            }
            @Override protected void onAttachedToWindow(){
                super.onAttachedToWindow();main.post(()->refreshWake());
            }
            @Override protected void onDetachedFromWindow(){
                super.onDetachedFromWindow();main.post(()->refreshWake());
            }
        };
        side=dp(130);
        still=new ImageView(ctx);
        still.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try(java.io.InputStream source=getAssets().open("tul-overlay.webp")){
            still.setImageBitmap(BitmapFactory.decodeStream(source));
        }catch(java.io.IOException e){throw new IllegalStateException("Tül texture unavailable",e);}
        avatar.addView(still,new FrameLayout.LayoutParams(-1,-1));
        updateAvatarPalette();
        try{makeAnimatedView(ctx);}catch(RuntimeException e){removeAnimated();}
        indicator=new View(ctx);
        FrameLayout.LayoutParams dot=new FrameLayout.LayoutParams(dp(7),dp(7),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        dot.bottomMargin=dp(6);
        avatar.addView(indicator,dot);
        indicator.setVisibility(View.GONE);
        avatar.setFocusable(true);
        avatar.setOnClickListener(v->tap());
        avatar.setOnLongClickListener(v->{stopSelf();return true;});
        avatar.setOnTouchListener(this::touch);
        slop=ViewConfiguration.get(ctx).getScaledTouchSlop();
        lp=new WindowManager.LayoutParams(side,side,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_SECURE,PixelFormat.TRANSLUCENT);
        lp.gravity=Gravity.TOP|Gravity.LEFT;
        lp.setTitle("ANITA • Tül");
        idle();
        placeFromPrefs();
        if(labVisible)avatar.setVisibility(View.GONE);
        window.addView(avatar,lp);
        syncPen();
        postWakeRefresh();
    }

    private static final String WEB="https://appassets.androidplatform.net/";
    private void makeAnimatedView(Context c){
        animated=new WebView(c);
        animated.setBackgroundColor(Color.TRANSPARENT);
        animated.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        WebSettings prefs=animated.getSettings();
        prefs.setJavaScriptEnabled(true);
        prefs.setAllowFileAccess(false);
        prefs.setAllowContentAccess(false);
        prefs.setBlockNetworkLoads(true);
        prefs.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        animated.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
                String url=r.getUrl().toString();
                try{
                    if((WEB+"float.html").equals(url))return new WebResourceResponse("text/html","UTF-8",getAssets().open("float.html"));
                    if((WEB+"tul-human.webp").equals(url))return new WebResourceResponse("image/webp",null,getAssets().open("tul-human.webp"));
                    if((WEB+"tul-overlay.webp").equals(url))return new WebResourceResponse("image/webp",null,getAssets().open("tul-overlay.webp"));
                }catch(java.io.IOException ignored){}
                return new WebResourceResponse("text/plain","UTF-8",new java.io.ByteArrayInputStream(new byte[0]));
            }
            @Override public void onPageFinished(WebView v,String url){
                if(v!=animated||!(WEB+"float.html").equals(url))return;
                animatedReady=true;
                if(still!=null)still.setVisibility(View.INVISIBLE);
                avatarEvent("visible",Boolean.toString(!labVisible));
                avatarEvent("voice",motion);
                updateAvatarPalette();
            }
            @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail){
                if(v==animated)removeAnimated();
                return true;
            }
        });
        avatar.addView(animated,new FrameLayout.LayoutParams(-1,-1));
        animated.loadUrl(WEB+"float.html");
    }
    private void removeAnimated(){
        animatedReady=false;
        if(still!=null)still.setVisibility(View.VISIBLE);
        if(animated!=null){
            WebView v=animated;animated=null;
            if(v.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)v.getParent()).removeView(v);
            v.destroy();
        }
    }
    private void avatarEvent(String kind,String value){
        if(closed||!animatedReady||animated==null)return;
        String safe=org.json.JSONObject.quote(value).replace("\u2028","\\u2028").replace("\u2029","\\u2029");
        animated.evaluateJavascript("window.anitaAvatarEvent&&window.anitaAvatarEvent('"+kind+"',"+safe+")",null);
    }

    // The pencil: a small movable button; one drawn box, one cropped picture, one answer.
    private View pen;
    private WindowManager.LayoutParams penLp;
    private PenView penSelect;
    private final Runnable penTimeout=this::closePenSelect;
    static void updatePen(){if(active!=null)active.syncPen();}
    private WindowManager.LayoutParams overlay(int width,int height,int flags){
        WindowManager.LayoutParams p=new WindowManager.LayoutParams(width,height,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_SECURE|flags,PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.LEFT;return p;
    }
    private void syncPen(){
        if(closed||avatar==null)return;
        if(!getSharedPreferences("anita_appearance",MODE_PRIVATE).getBoolean("pen",false)){removePen();return;}
        if(pen==null){
            android.widget.TextView button=new android.widget.TextView(overlayContext);
            button.setText("✎");button.setTextSize(22);button.setTextColor(0xffeafaff);button.setGravity(Gravity.CENTER);
            button.setContentDescription("Kalem: ekrandan bir kutu seç");
            android.graphics.drawable.GradientDrawable round=new android.graphics.drawable.GradientDrawable();
            round.setShape(android.graphics.drawable.GradientDrawable.OVAL);round.setColor(0xee04101f);round.setStroke(dp(1),0xff38d5ff);
            button.setBackground(round);
            button.setOnClickListener(v->penTap());
            button.setOnTouchListener(new View.OnTouchListener(){
                private float downX,downY;private int startX,startY;private boolean moved;
                @Override public boolean onTouch(View v,MotionEvent e){
                    switch(e.getActionMasked()){
                        case MotionEvent.ACTION_DOWN:downX=e.getRawX();downY=e.getRawY();startX=penLp.x;startY=penLp.y;moved=false;return true;
                        case MotionEvent.ACTION_MOVE:
                            float x=e.getRawX()-downX,y=e.getRawY()-downY;
                            if(!moved&&x*x+y*y>slop*slop)moved=true;
                            if(moved){int[] r=penRoom();penLp.x=FloatPosition.limit(startX+Math.round(x),r[0]);penLp.y=FloatPosition.limit(startY+Math.round(y),r[1]);movePen();}
                            return true;
                        case MotionEvent.ACTION_UP:
                            if(moved){int[] r=penRoom();prefs().edit().putFloat("penX",FloatPosition.fraction(penLp.x,r[0])).putFloat("penY",FloatPosition.fraction(penLp.y,r[1])).apply();}
                            else v.performClick();
                            return true;
                        default:return true;
                    }
                }
            });
            penLp=overlay(dp(44),dp(44),WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);penLp.setTitle("ANITA Kalem");
            if(Build.VERSION.SDK_INT>=30){penLp.setFitInsetsTypes(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());penLp.setFitInsetsIgnoringVisibility(true);}
            placePen();
            try{window.addView(button,penLp);pen=button;}catch(RuntimeException e){toast("Kalem simgesi açılamadı.");return;}
        }
        showPen();
    }
    private int[] penRoom(){int[] r=room();return new int[]{r[0]+side-dp(44),r[1]+side-dp(44)};}
    private void placePen(){
        int[] r=penRoom();
        penLp.x=FloatPosition.offset(prefs().getFloat("penX",.98f),r[0]);penLp.y=FloatPosition.offset(prefs().getFloat("penY",.5f),r[1]);
    }
    private void movePen(){if(pen!=null&&pen.isAttachedToWindow())window.updateViewLayout(pen,penLp);}
    private void showPen(){if(pen!=null)pen.setVisibility(labVisible||captureHidden||penSelect!=null?View.GONE:View.VISIBLE);}
    private void removePen(){
        closePenSelect();
        if(pen!=null){try{window.removeViewImmediate(pen);}catch(RuntimeException ignored){}pen=null;}
    }
    private void closePenSelect(){
        main.removeCallbacks(penTimeout);
        if(penSelect==null)return;
        try{window.removeViewImmediate(penSelect);}catch(RuntimeException ignored){}
        penSelect=null;showPen();
    }
    /** Every reason not to take a picture is checked before the drawing layer opens. */
    private void penTap(){
        if(closed||labVisible||captureHidden||penSelect!=null||!Settings.canDrawOverlays(this))return;
        if(!getSharedPreferences("gemini_settings",MODE_PRIVATE).getBoolean("gemini_on",false)||!keys.hasKey()){toast("Gemini kapalı.");return;}
        if(Build.VERSION.SDK_INT<30){toast("Kalem için Android 11 veya üstü gerekiyor.");return;}
        AnitaScreen access=AnitaScreen.active;
        if(access==null){toast("ANITA’da Ekran komutları iznini aç.");return;}
        if(screenBusy||busy||access.running()){toast("Önceki iş sürüyor.");return;}
        if(access.blocked()){toast("Banka, ödeme ve şifre uygulamalarında kalem görüntü almaz.");return;}
        voice.cancelListening();voice.stopSpeech();
        if(live!=null&&!livePaused)live.localCommandFeedback(); // quiet while drawing
        android.graphics.Rect screen=window.getMaximumWindowMetrics().getBounds();
        penSelect=new PenView(overlayContext,screen.width(),screen.height(),box->{
            closePenSelect();
            if(box!=null)penCapture(box);
        });
        WindowManager.LayoutParams p=overlay(-1,-1,WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        p.setTitle("ANITA Kalem seçimi");p.setFitInsetsTypes(0);
        p.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        try{window.addView(penSelect,p);}catch(RuntimeException e){penSelect=null;toast("Kalem açılamadı.");return;}
        showPen();main.postDelayed(penTimeout,15000);
    }
    private void penCapture(int[] box){
        AnitaScreen access=AnitaScreen.active;
        if(closed||labVisible||access==null||screenBusy)return;
        screenBusy=true;refreshWake();
        access.run(ScreenCommand.PEN,new AnitaScreen.Client(){
            @Override public boolean canAct(){return !closed&&!labVisible&&Settings.canDrawOverlays(AnitaFloat.this);}
            @Override public int[] crop(){return box;}
            @Override public void hideForScreenshot(boolean hide){
                captureHidden=hide;hideCards(hide);
                if(!closed&&avatar!=null)avatar.setVisibility(hide||labVisible?View.GONE:View.VISIBLE);
            }
            @Override public void done(String message){
                captureHidden=false;screenBusy=false;hideCards(false);
                if(!closed){if(avatar!=null&&!labVisible)avatar.setVisibility(View.VISIBLE);if(message!=null)toast(message);refreshWake();postWakeRefresh();}
            }
            @Override public void image(byte[] jpeg){penAnswer(jpeg);}
        });
    }
    private void penAnswer(byte[] jpeg){
        if(closed||labVisible)return;
        final GeminiLive session=live!=null&&!livePaused?live:null;
        final int ticket=++generation,heard=session==null?0:session.speechCount();
        if(session==null&&live==null){busy=true;refreshWake();stateUi("Kalem: Gemini’ye soruyorum",0xffffcf89);}
        toast("Seçim Gemini’ye gönderiliyor.");
        askAboutScreen(jpeg,ScreenCommand.PEN,(answer,failure)->{
            if(ticket!=generation)return;
            if(busy){busy=false;idle();refreshWake();}
            if(failure!=null){toast(failure);return;}
            showPenCard(answer);
            if(session!=null){
                // Talking meanwhile keeps the card but skips the reading.
                if(live==session&&!livePaused&&session.speechCount()==heard)session.speakTranslation(answer);
            }else if(live==null)voice.speak(answer);
        });
    }
    private void showPenCard(String text){
        if(!cardAllowed())return;
        HoloCard[] card=new HoloCard[1];
        try{
            card[0]=PromptCard.view(overlayContext,"pen","Kalem",text,()->{
                closeCard(card[0]);
                voice.stopSpeech();if(live!=null&&!livePaused)live.localCommandFeedback();
            });
            addCard(card[0],null,"ANITA Kalem");
        }catch(RuntimeException ex){closeCard(card[0]);toast("Kalem kartı açılamadı.");}
    }

    private int[] room(){
        int w,h;
        if(Build.VERSION.SDK_INT>=30){
            WindowMetrics m=window.getCurrentWindowMetrics();
            Insets i=m.getWindowInsets().getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            w=m.getBounds().width()-i.left-i.right;h=m.getBounds().height()-i.top-i.bottom;
            lp.setFitInsetsTypes(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            lp.setFitInsetsIgnoringVisibility(true);
        }else{
            android.util.DisplayMetrics metrics=new android.util.DisplayMetrics();
            window.getDefaultDisplay().getMetrics(metrics);
            w=metrics.widthPixels;h=metrics.heightPixels;
        }
        return new int[]{Math.max(0,w-side),Math.max(0,h-side)};
    }
    private SharedPreferences prefs(){return getSharedPreferences("anita_float_position",MODE_PRIVATE);}
    private void placeFromPrefs(){
        int[] room=room();
        lp.x=FloatPosition.offset(prefs().getFloat("x",.98f),room[0]);
        lp.y=FloatPosition.offset(prefs().getFloat("y",.18f),room[1]);
    }
    @Override public void onConfigurationChanged(Configuration c){
        super.onConfigurationChanged(c);
        closePenSelect(); // the drawn coordinates no longer fit
        if(avatar!=null)main.post(()->{if(avatar!=null){placeFromPrefs();position();placeCards();if(pen!=null){placePen();movePen();}}});
    }
    private void position(){try{window.updateViewLayout(avatar,lp);}catch(RuntimeException e){stopSelf();}}
    private boolean touch(View v,MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                downX=e.getRawX();downY=e.getRawY();startX=lp.x;startY=lp.y;moved=false;held=false;
                main.postDelayed(hold,ViewConfiguration.getLongPressTimeout());return true;
            case MotionEvent.ACTION_MOVE:
                if(held)return true;
                float x=e.getRawX()-downX,y=e.getRawY()-downY;
                if(!moved&&x*x+y*y>slop*slop){moved=true;main.removeCallbacks(hold);}
                if(moved){
                    int[] r=room();lp.x=FloatPosition.limit(startX+Math.round(x),r[0]);lp.y=FloatPosition.limit(startY+Math.round(y),r[1]);position();
                }
                return true;
            case MotionEvent.ACTION_UP:
                main.removeCallbacks(hold);
                if(moved){int[] r=room();prefs().edit().putFloat("x",FloatPosition.fraction(lp.x,r[0])).putFloat("y",FloatPosition.fraction(lp.y,r[1])).apply();placeCards();}
                else if(!held)v.performClick();
                return true;
            case MotionEvent.ACTION_POINTER_DOWN:
                main.removeCallbacks(hold);held=true;return true;
            case MotionEvent.ACTION_CANCEL:
                main.removeCallbacks(hold);return true;
            default:return true;
        }
    }
    private void configureWake(){
        wake=new AnitaWake(this,new AnitaWake.Listener(){
            public void started(int id){if(!closed){handoff.started(id);if(!wakeReadyOnce&&wakeOn){wakeReadyOnce=true;toast("Anita diyerek uyandırabilirsin.");}}}
            public void detected(int id){if(!closed)handoff.detected(id);}
            public void stopped(int id){if(handoff!=null)handoff.stopped(id);}
            public void failed(int id){if(!closed)handoff.failed(id);}
        });
        handoff=new WakeHandoff(new WakeHandoff.Host(){
            public void startWake(int id){wake.arm(id);}
            public void stopWake(int id){wake.disarm(id);}
            public void startCommand(boolean auto){if(liveAllowed){handoff.commandFinished();beginLive();}else startCommandRecognition(auto);}
            public void stopCommand(){voice.cancelListening();}
            public void schedule(long ms,Runnable r){main.postDelayed(r,ms);}
            public void wakeUnavailable(){
                wakeOn=false;
                if(notificationBuilder!=null){try{getSystemService(NotificationManager.class).notify(ID,notificationBuilder.setContentText("Mikrofon yalnızca avatara dokununca açılır.").build());}catch(RuntimeException ignored){}}
                if(!wakeFailure&&!closed){wakeFailure=true;toast("Sesle uyandırma durdu. Dokunarak konuşmaya devam edebilirsin.");}
            }
        });
        handoff.setEnabled(true);
    }
    private void refreshWake(){
        if(handoff==null||closed)return;
        KeyguardManager keyguard=getSystemService(KeyguardManager.class);
        boolean visible=!labVisible&&!captureHidden&&avatar!=null&&avatar.isAttachedToWindow()&&
            avatar.getVisibility()==View.VISIBLE&&avatar.getWindowVisibility()==View.VISIBLE&&
            Settings.canDrawOverlays(this)&&(keyguard==null||!keyguard.isDeviceLocked());
        // Stop before updating the busy flag when an overlay goes away.
        if(!visible)handoff.setVisible(false);
        handoff.setBusy(live!=null||liveStarting||busy||screenBusy||voice.isSpeaking()||(voice.isListening()&&!handoff.isCommand()));
        if(visible)handoff.setVisible(true);
    }
    private void postWakeRefresh(){
        if(handoff==null||closed||avatar==null)return;
        avatar.post(()->refreshWake());
        main.postDelayed(()->refreshWake(),250);
        main.postDelayed(()->refreshWake(),1000);
    }
    private void closeCards(){for(int i=0;i<cards.length;i++)closeSlot(i);}
    private void closeSlot(int i){
        if(cards[i]==null)return;
        try{window.removeViewImmediate(cards[i].card.view);}catch(RuntimeException ignored){}
        cards[i]=null;
    }
    /** Kapat on one card; a searched reply closed by hand stays away for the rest of its turn. */
    private void closeCard(HoloCard card){
        for(int i=0;i<cards.length;i++)if(cards[i]!=null&&cards[i].card==card){
            if(cards[i].search!=null)dismissedTurn=Math.max(dismissedTurn,cards[i].search.turn);
            closeSlot(i);
        }
    }
    private void requestFact(FactData.Query query){
        GeminiLive session=live;
        int turn=session.speechCount();
        session.localCommandFeedback();
        closeCards();
        new Thread(()->{
            try{
                FactData.Result result=FactData.load(query);
                main.post(()->{
                    if(!factCurrent(session,turn))return;
                    HoloCard[] card=new HoloCard[1];
                    try{
                        card[0]=new HoloCard(overlayContext,()->closeCard(card[0]),null);
                        card[0].showFact(result.card);
                        addCard(card[0],null,"ANITA Bilgi");
                    }catch(RuntimeException ex){closeCard(card[0]);toast("Bilgi kartı açılamadı.");}
                    session.speakFact(result.speech);
                });
            }catch(Exception ex){
                main.post(()->{if(factCurrent(session,turn))toast("Güncel veri alınamadı. Şehri veya bağlantıyı kontrol et.");});
            }
        },"AnitaFact").start();
    }
    private boolean factCurrent(GeminiLive session,int turn){
        return !closed&&!livePaused&&live==session&&session.factCurrent(turn)&&cardAllowed();
    }
    private void showPromptCard(String text){
        if(text==null||text.isEmpty()||!cardAllowed())return;
        HoloCard[] card=new HoloCard[1];
        try{card[0]=PromptCard.view(overlayContext,text,()->closeCard(card[0]));addCard(card[0],null,"ANITA Prompt");}
        catch(RuntimeException ex){closeCard(card[0]);toast("Prompt kartı açılamadı.");}
    }
    /** Called repeatedly while a reply arrives: one card per turn. */
    private void showSearchCard(SearchTurn.Result result){
        // Off unless chosen in the app's settings; prompt cards are not affected.
        if(!getSharedPreferences("anita_appearance",MODE_PRIVATE).getBoolean("searchCard",false))return;
        if(!cardAllowed()||result.turn==dismissedTurn)return;
        SearchCard shown=null;
        for(Shown s:cards)if(s!=null&&s.search!=null&&s.search.turn==result.turn)shown=s.search;
        try{
            if(shown==null){
                SearchCard[] card=new SearchCard[1];
                card[0]=shown=new SearchCard(overlayContext,lastQuestion,()->closeCard(card[0].card));
                shown.turn=result.turn;addCard(shown.card,shown,"ANITA Arama");
            }
            shown.update(result);
        }catch(RuntimeException ex){dismissedTurn=result.turn;if(shown!=null)closeCard(shown.card);toast("Arama kartı açılamadı.");}
    }
    private boolean cardAllowed(){return liveSurfaceVisible()&&!captureHidden&&!screenBusy;}
    /** Takes a free slot, or the oldest card's. */
    private void addCard(HoloCard card,SearchCard search,String name){
        long[] opened=new long[cards.length];
        for(int i=0;i<cards.length;i++)if(cards[i]!=null)opened[i]=cards[i].opened;
        int slot=CardSlots.pick(opened);closeSlot(slot);
        Shown shown=new Shown();shown.card=card;shown.search=search;shown.opened=++cardsOpened;
        shown.lp=new WindowManager.LayoutParams(0,0,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_SECURE,PixelFormat.TRANSLUCENT);
        shown.lp.gravity=Gravity.TOP|Gravity.LEFT;shown.lp.setTitle(name);
        cards[slot]=shown;sizeCard(slot);
        card.height=px->{for(int i=0;i<cards.length;i++)if(cards[i]==shown){shown.content=px;sizeCard(i);}};
        window.addView(card.view,shown.lp);
    }
    /** As tall as its content, inside the slot's space and clear of the avatar. */
    private void sizeCard(int slot){
        Shown shown=cards[slot];if(shown==null)return;
        int[] space=room();int screenW=space[0]+side,width=Math.min(dp(260),screenW-dp(16));
        int[] band=CardSlots.place(slot,screenW,space[1]+side,width,dp(8),lp.x,lp.y,side);
        int height=band[2]-band[1];if(shown.content>0)height=Math.min(height,shown.content);
        int top=slot==CardSlots.BOTTOM?band[2]-height:band[1];
        WindowManager.LayoutParams p=shown.lp;
        if(p.x==band[0]&&p.y==top&&p.width==width&&p.height==height)return;
        p.x=band[0];p.y=top;p.width=width;p.height=height;
        if(shown.card.view.isAttachedToWindow())window.updateViewLayout(shown.card.view,p);
    }
    private void placeCards(){for(int i=0;i<cards.length;i++)sizeCard(i);}
    private void hideCards(boolean hide){for(Shown s:cards)if(s!=null)s.card.view.setVisibility(hide?View.GONE:View.VISIBLE);showPen();}
    private void visibility(){
        if(avatar==null||closed)return;
        main.removeCallbacks(hold);
        if(labVisible&&handoff!=null)handoff.setVisible(false);
        if(labVisible){
            closePenSelect();closeCards();stopLive();
            if(AnitaScreen.active!=null)AnitaScreen.active.cancel();
            generation++;busy=false;voice.cancelListening();voice.stopSpeech();
        }
        avatar.setVisibility(labVisible||captureHidden?View.GONE:View.VISIBLE);
        if(animated!=null){
            if(labVisible){avatarEvent("visible","false");animated.onPause();}
            else{animated.onResume();avatarEvent("visible","true");}
        }
        showPen();idle();refreshWake();postWakeRefresh();
    }
    private void stateUi(String label,int tint){
        if(avatar==null)return;
        if(indicator!=null){
            GradientDrawable dot=new GradientDrawable();
            dot.setShape(GradientDrawable.OVAL);dot.setColor(tint);dot.setStroke(dp(1),0xff0f1828);
            indicator.setBackground(dot);
            indicator.setVisibility(tint==0xffa6d7fa?View.GONE:View.VISIBLE);
        }
        avatar.setContentDescription("ANITA · "+label);
    }
    private void idle(){motion="idle";avatarEvent("voice",motion);if(livePaused)stateUi("Canlı sohbet duraklatıldı · devam etmek için Anita de veya dokun",0xffb0b8c5);else stateUi(liveAllowed?"Canlı sohbet için Anita de veya dokun":"Dokun ve yerel komut ver",0xffa6d7fa);}
    private void toast(String s){
        if(!closed)Toast.makeText(this,s,Toast.LENGTH_SHORT).show();
    }
    private void tap(){
        if(closed||labVisible||captureHidden||avatar==null||!avatar.isAttachedToWindow()||
            !Settings.canDrawOverlays(this))return;
        if(live!=null){if(livePaused){resumePending=true;toast("Canlı sohbet yeniden bağlanacak.");}else pauseLive();return;}
        if(liveStarting){stopLive();return;}
        if(AnitaScreen.active!=null&&AnitaScreen.active.running()){AnitaScreen.active.cancel();return;}
        if(voice.isListening()){voice.cancelListening();return;}
        if(voice.isSpeaking()){voice.stopSpeech();return;}
        if(busy){toast("ANITA yanıt hazırlıyor.");return;}
        if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){stopSelf();return;}
        // A received tap proves that the surface is visible, even if the window callback lagged.
        if(handoff!=null){handoff.tapFromSurface();return;}
        if(liveAllowed)beginLive();else startCommandRecognition(false);
    }
    private void startCommandRecognition(boolean auto){
        KeyguardManager keyguard=getSystemService(KeyguardManager.class);
        if(closed||labVisible||busy||screenBusy||live!=null||liveStarting||!Settings.canDrawOverlays(this)||(auto&&keyguard!=null&&keyguard.isDeviceLocked())){
            if(handoff!=null)handoff.commandFinished();return;
        }
        if(!systemOnly&&voice.canListenOnDevice()){voice.listen(true,auto);return;}
        if(allowSystem&&SpeechRecognizer.isRecognitionAvailable(this)){systemOnly=true;voice.listen(false,auto);return;}
        if(handoff!=null)handoff.commandFinished();
        problem("Cihaz içi Türkçe tanıma yok. ANITA’da ses ayarını kontrol et.");
    }
    @Override public void state(String s){
        motion=s;avatarEvent("voice",s);
        switch(s){
            case "starting":stateUi("Mikrofon hazırlanıyor",0xffffcf89);break;
            case "listening":stateUi("Dinliyorum",0xff65f6ba);break;
            case "processing":stateUi("İşliyorum",0xffffcf89);break;
            case "speaking":stateUi("Konuşuyorum",0xffcbb5ff);break;
            case "idle":finishLocalFeedback();if(handoff!=null)handoff.commandFinished();if(!busy&&live==null&&!liveStarting)idle();break;
        }
        refreshWake();
    }
    @Override public void problem(String s){finishLocalFeedback();if(!busy)idle();refreshWake();toast(s);}
    @Override public void systemFallback(){
        if(allowSystem&&!systemOnly&&SpeechRecognizer.isRecognitionAvailable(this)){
            systemOnly=true;
            // Require another deliberate tap; the on-device attempt might already have heard speech.
            problem("Cihaz içi tanıma yok. Sistem sesiyle denemek için tekrar dokun.");
        }else problem("Türkçe tanıma başlatılamadı. ANITA’da ses ayarını kontrol et.");
    }
    @Override public void transcript(String value){
        if(closed||labVisible||busy||live!=null||liveStarting||avatar==null||avatar.getWindowVisibility()!=View.VISIBLE
           ||!Settings.canDrawOverlays(this))return;
        avatarEvent("heard",value);
        if(KarargahCommand.open(value)){KarargahActivity.open(this);idle();refreshWake();return;}
        if(LiveModeCommand.start(value)){beginLive();return;}
        if(NavigationCommand.parse(value)!=null){openNavigation(value);return;}
        UpdateReviewSpec.Scope scope=UpdateReviewSpec.parse(value);
        if(scope!=null){requestUpdateReview(scope,null);return;}
        ReminderCommand reminder=ReminderCommand.parse(value,java.time.LocalDateTime.now());
        if(reminder!=null){handleReminder(reminder,null);return;}
        Memory memory=Memory.parse(value);
        if(memory!=null){
            String reply=Lab.remember(this,memory);
            if(memory.kind!=Memory.Kind.LIST)toast(reply);
            voice.speak(reply);return;
        }
        CalendarCommand calendar=CalendarCommand.parse(value,java.time.LocalDateTime.now());
        if(calendar!=null){
            CalendarAccess.Reply reply=CalendarAccess.run(this,calendar);
            if(!reply.secret)toast(reply.text);
            askCalendar(calendar);
            voice.speak(reply.text);return;
        }
        ScreenCommand screen=ScreenCommand.parse(value);
        if(screen!=null){
            AnitaScreen access=AnitaScreen.active;
            if(access==null){problem("ANITA’da Ekran komutları iznini aç.");return;}
            if(screen.inMemory()&&!geminiOn){problem("Ekrana bakmak için ANITA’da Gemini’yi aç.");return;}
            screenBusy=true;refreshWake();stateUi("Ekran komutu uygulanıyor",0xffffcf89);
            access.run(screen,new AnitaScreen.Client(){
                @Override public boolean canAct(){
                    return !closed&&!labVisible&&avatar!=null&&Settings.canDrawOverlays(AnitaFloat.this)
                        &&(captureHidden||avatar.getWindowVisibility()==View.VISIBLE);
                }
                @Override public void hideForScreenshot(boolean hide){
                    captureHidden=hide;hideCards(hide);
                    if(!closed&&avatar!=null){
                        avatar.setVisibility(hide||labVisible?View.GONE:View.VISIBLE);
                        refreshWake();if(!hide)postWakeRefresh();
                    }
                }
                @Override public void done(String message){
                    screenBusy=false;if(!closed){if(message!=null)problem(message);else idle();refreshWake();}
                }
                @Override public void image(byte[] jpeg){look(jpeg,screen==ScreenCommand.TRANSLATE);}
            });
            return;
        }
        SystemCommand device=SystemCommand.parse(value);
        if(device!=null){
            screenBusy=true;refreshWake();
            TabletSystem.Result result=TabletSystem.run(this,device);
            screenBusy=false;
            if(closed||labVisible)return;
            if(result.text!=null){
                // System feedback remains local, never goes to Gemini.
                toast(result.text);
                if(result.speak)voice.speak(result.text);
                else {idle();refreshWake();}
            }else {idle();refreshWake();}
            return;
        }
        VoiceCommand command=VoiceCommand.parse(value);
        if(command!=null){
            TabletActions.Result result=TabletActions.run(this,command);
            if(result!=null){
                if(result.success){if(command.kind==VoiceCommand.Kind.APP_SEARCH&&result.message!=null)toast(result.message);idle();}
                else{problem(result.message);voice.speak("Uygulamayı açamadım. ANITA’daki Uygulamalar listesine bak.");}
                return;
            }
        }
        String reaction=LocalReaction.reply(value);
        if(reaction!=null){voice.speak(reaction);return;}
        if(SystemCommand.looksLikeLocal(value)){problem("Komutu tam anlayamadım. Örneğin ekran parlaklığını yüzde yirmi yap diyebilirsin.");return;}
        problem(liveAllowed?"Sohbet için avatara dokun veya Anita de.":"Yerel komut modu. Sohbet için Yüzen Gemini Live’ı aç.");
    }
    private interface LookResult{void done(String answer,String failure);}
    /** Sends one screen image to Gemini over REST. Nothing is stored. The result arrives on the main thread. */
    private void askAboutScreen(byte[] jpeg,ScreenCommand kind,LookResult result){
        final GeminiChat.Model model=lookModel;
        new Thread(()->{
            String text=null,error=null;
            try{
                String key=keys.read();
                if(key==null)error="Gemini anahtarını ANITA’da kaydet.";
                else text=GeminiChat.post(model,key,kind==ScreenCommand.PEN?GeminiChat.penBody(jpeg):kind==ScreenCommand.TRANSLATE?GeminiChat.translateBody(jpeg):GeminiChat.lookBody(jpeg)).text;
            }catch(GeminiChat.ChatException e){error=e.getMessage();}
            catch(java.io.IOException e){error="Gemini bağlantısı kurulamadı. İnterneti kontrol et.";}
            catch(Exception e){error="Gemini yanıtı işlenemedi.";}
            final String answer=text,failure=error;
            main.post(()->{
                if(closed)return;
                KeyguardManager lock=getSystemService(KeyguardManager.class);
                if(lock==null||!lock.isDeviceLocked())result.done(answer,failure);
                else if(busy){busy=false;idle();refreshWake();}
            });
        },"anita-look").start();
    }
    private void look(byte[] jpeg,boolean translate){
        if(closed||labVisible)return;
        final int ticket=++generation;
        busy=true;refreshWake();stateUi(translate?"Ekranı çeviriyorum":"Ekrana bakıyorum",0xffffcf89);
        askAboutScreen(jpeg,translate?ScreenCommand.TRANSLATE:ScreenCommand.LOOK,(answer,failure)->{
            if(ticket!=generation)return;
            busy=false;
            if(failure!=null){problem(failure);return;}
            idle();refreshWake();if(!translate)toast(answer);voice.speak(answer);
        });
    }
    /** Live: the image never enters the session; only its description is read by the Live voice. */
    private void lookLive(GeminiLive session,byte[] jpeg,boolean translate){
        if(closed||labVisible||live!=session||livePaused)return;
        final int ticket=++generation,heard=session.speechCount();
        toast(translate?"Ekranı çeviriyorum.":"Ekrana bakıyorum.");
        askAboutScreen(jpeg,translate?ScreenCommand.TRANSLATE:ScreenCommand.LOOK,(answer,failure)->{
            if(ticket!=generation||live!=session||livePaused||!liveSurfaceVisible())return;
            if(failure!=null){toast(failure);return;}
            if(session.speechCount()!=heard){toast("Yeniden konuştun; ekran yanıtı okunmadı.");return;}
            if(translate)session.speakTranslation(answer);else session.speakScreen(answer);
        });
    }
    private boolean liveSurfaceVisible(){
        KeyguardManager lock=getSystemService(KeyguardManager.class);
        return !closed&&!labVisible&&avatar!=null&&avatar.isAttachedToWindow()&&((screenBusy&&captureHidden)||(avatar.getVisibility()==View.VISIBLE
          &&avatar.getWindowVisibility()==View.VISIBLE))&&Settings.canDrawOverlays(this)
          &&checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==android.content.pm.PackageManager.PERMISSION_GRANTED
          &&(lock==null||!lock.isDeviceLocked());
    }
    private void liveNotification(boolean active){
        if(notificationBuilder==null)return;
        try{getSystemService(NotificationManager.class).notify(ID,notificationBuilder.setContentText(active?
          "Gemini Live · Ses Google’a gidiyor; duraklatmak için dur de veya dokun.":
          livePaused?(wakeOn?"Canlı sohbet duraklatıldı · yalnızca yerel Anita uyandırması açık.":"Canlı sohbet duraklatıldı · mikrofon kapalı."):wakeOn?"Anita adı cihazda algılanıyor; kapatmak için basılı tut.":"Mikrofon yalnızca avatara dokununca açılır.").build());}catch(RuntimeException ignored){}
    }
    private void beginLive(){
        if(!liveAllowed){problem("ANITA’da Gemini’yi aç; Yüzen ANITA’yı yeniden açarken Yüzen Gemini Live seçeneğini işaretle.");return;}
        if(!liveSurfaceVisible()||busy||screenBusy||live!=null||liveStarting)return;
        String chosenVoice=Lab.selectedLiveVoice(this);
        boolean voiceChanged=!chosenVoice.equals(attemptVoice);
        boolean resume=livePaused&&!voiceChanged&&android.os.SystemClock.elapsedRealtime()+20000<liveDeadline;
        if(voiceChanged&&livePaused)toast("Ses değişti; yeni sohbet açılıyor.");
        attemptVoice=chosenVoice;
        crosscheck.clear();
        if(!resume){resumeHandle=null;attemptModel=liveModel;attemptFallback=liveFallback;liveDeadline=android.os.SystemClock.elapsedRealtime()+30*60*1000;}
        if(livePaused&&resumeHandle==null)toast("Önceki bağlam kullanılamıyor; yeni sohbet açılıyor.");
        livePaused=false;resumePending=false;
        liveStarting=true;commandAfterLive=null;liveAddressUntil=0;int token=++liveGeneration;
        voice.cancelListening();voice.stopSpeech();refreshWake();
        stateUi("Gemini Live hazırlanıyor",0xffe8b971);
        toast(resumeHandle!=null?"Canlı sohbet devam ediyor. Yeşil ışığı bekle.":"Canlı sohbet bağlanıyor. Yeşil ışığı bekle.");
        main.postDelayed(()->startAfterMicReleased(token,0),800);
    }
    private void startAfterMicReleased(int token,int attempt){
        if(closed||token!=liveGeneration||!liveStarting)return;
        if(!liveSurfaceVisible()){stopLive();return;}
        if((handoff!=null&&handoff.isWakeActive())||voice.isListening()||voice.isSpeaking()){
            if(attempt>=10){stopLive();problem("Yerel mikrofon henüz boşa çıkmadı. Yeniden dene.");return;}
            main.postDelayed(()->startAfterMicReleased(token,attempt+1),200);return;
        }
        try{
            String key=keys.read();
            if(key==null){stopLive();problem("Gemini anahtarını ANITA’da kaydet.");return;}
            final String thisHandle=resumeHandle;
            live=new GeminiLive(new GeminiLive.Listener(){
                private boolean readyAnnounced;
                @Override public void polite(){Lab.personaOff(AnitaFloat.this);}
                @Override public void state(String phase,String detail){
                    if(livePaused)return;
                    if(closed||!liveSurfaceVisible()){stopLive();return;}
                    if(!readyAnnounced&&"listening".equals(phase)){readyAnnounced=true;toast("Canlı sohbet hazır · uygulama adını ve aç komutunu söyle.");}
                    motion=phase;avatarEvent("voice",phase);
                    stateUi(detail,"speaking".equals(phase)?0xffcbb5ff:"listening".equals(phase)?0xff65f6ba:0xffe8b971);
                }
                @Override public void promptText(String text){if(!closed&&live!=null&&!livePaused)showPromptCard(text);}
                @Override public void searchResult(SearchTurn.Result result){if(!closed&&live!=null&&!livePaused)showSearchCard(result);}
                @Override public void silent(){pauseLive();}
                @Override public void researchSources(String detail){if(!closed&&live!=null&&liveSurfaceVisible())toast(detail);}
                @Override public void localCandidate(String command,long elapsedMs){if(!closed&&live!=null&&!livePaused&&liveSurfaceVisible()){toast("Yerel ölçüm: "+command+" · "+elapsedMs+" ms (işlem yok)");showCrosscheck(crosscheck.local(command,android.os.SystemClock.elapsedRealtime()));}}
                @Override public void userTurn(String text){
                    lastQuestion=text.substring(0,Math.min(200,text.length()));
                    if(closed||live==null||livePaused||!liveSurfaceVisible())return;
                    if(liveLocalProbe)showCrosscheck(crosscheck.cloud(LocalShortCommand.normalizedIntent(text),android.os.SystemClock.elapsedRealtime()));
                    if(LiveModeCommand.pause(text)){live.localCommandFeedback();pauseLive();return;}
                    if(screenBusy||captureHidden)return;
                    if(KarargahCommand.open(text)){liveAddressUntil=0;live.localCommandFeedback();KarargahActivity.open(AnitaFloat.this);return;}
                    UpdateReviewSpec.Scope scope=UpdateReviewSpec.parse(text);
                    if(scope!=null){liveAddressUntil=0;live.localCommandFeedback();requestUpdateReview(scope,live);return;}
                    ReminderCommand reminder=ReminderCommand.parse(text,java.time.LocalDateTime.now());
                    if(reminder!=null){liveAddressUntil=0;live.localCommandFeedback();handleReminder(reminder,live);return;}
                    FactData.Query fact=FactData.parse(text);
                    if(fact!=null){liveAddressUntil=0;requestFact(fact);return;}
                    String normalized=LiveModeCommand.normalized(text);
                    long now=android.os.SystemClock.elapsedRealtime();
                    if(normalized.matches("(?:hey )?anita")){liveAddressUntil=now+8000;return;}
                    String candidate=text;
                    if(!normalized.matches("^(?:hey )?anita .+")&&now<=liveAddressUntil)candidate="Anita "+text;
                    liveAddressUntil=0;
                    String cmd=LiveModeCommand.stopOrCommand(candidate);
                    if(cmd==null){
                        if(LiveModeCommand.start(text)){toast("Canlı sohbet zaten açık.");return;}
                        VoiceCommand bare=LiveModeCommand.bareApp(candidate);
                        if(bare!=null){
                            TabletActions.Result opened=TabletActions.run(AnitaFloat.this,bare);
                            if(opened!=null){live.localCommandFeedback();closeCards();if(opened.message!=null)toast(opened.message);return;}
                        }
                        if(normalized.length()<=100&&normalized.matches(".*(?:^| )(?:ac|kapat|kis|ayarla|paylas|kilitle|cek)(?: |$).*"))toast("Live duydu: "+text+" · Komut eşleşmedi.");
                        return;
                    }
                    if(cmd.isEmpty()){commandAfterLive="";live.close();return;}
                    if(Memory.parse(cmd)==null&&ReminderCommand.parse(cmd,java.time.LocalDateTime.now())==null)toast("Yerel komut: "+cmd);executeLiveLocal(cmd);
                }
                @Override public void ended(String message){ended(message,false);}
                @Override public void ended(String message,boolean retryable){
                    GeminiLive endedSession=live;live=null;liveStarting=false;
                    String cmd=commandAfterLive;commandAfterLive=null;
                    if(closed)return;
                    if(livePaused&&token==liveGeneration){if(endedSession!=null&&endedSession.resumeHandle()!=null)resumeHandle=endedSession.resumeHandle();liveNotification(false);idle();refreshWake();if(resumePending&&liveSurfaceVisible()){resumePending=false;beginLive();}return;}
                    liveNotification(false);
                    if(!liveSurfaceVisible())return;
                    if(thisHandle!=null&&!readyAnnounced&&token==liveGeneration&&cmd==null&&!message.equals("Gemini Live kapandı.")&&android.os.SystemClock.elapsedRealtime()+20000<liveDeadline){resumeHandle=null;liveStarting=true;refreshWake();toast("Önceki sohbet geri yüklenemedi; yeni sohbet açılıyor.");main.postDelayed(()->startAfterMicReleased(token,0),800);return;}
                    if(retryable&&attemptFallback&&token==liveGeneration&&cmd==null&&android.os.SystemClock.elapsedRealtime()+20000<liveDeadline&&!screenBusy){attemptFallback=false;attemptModel=GeminiLive.FALLBACK;resumeHandle=null;liveStarting=true;refreshWake();stateUi("3.8 Live bağlanıyor",0xffe8b971);toast("4 Live bağlantısı kesildi. 3.8 Live ile yeni oturum açılıyor.");main.postDelayed(()->startAfterMicReleased(token,0),800);return;}
                    idle();
                    if(cmd!=null&&!cmd.isEmpty()){transcript(cmd);refreshWake();}
                    else{refreshWake();toast(cmd==null?message:"Yerel komut modu hazır. Anita diyerek komut verebilirsin.");}
                }
            },true,liveResearch,attemptModel,liveDeadline-android.os.SystemClock.elapsedRealtime(),thisHandle);
            if(liveLocalProbe)live.enableLocalProbe(this);
            liveStarting=false;liveNotification(true);refreshWake();toast(GeminiLive.modelLabel(attemptModel)+" bağlanıyor · Ses Google’a gönderiliyor. Duraklatmak için dur de veya avatara dokun.");
            live.notes(Lab.notesForGemini(this));live.persona(Lab.personaForGemini(this));live.voice(attemptVoice);
            live.start(key);
        }catch(Exception e){stopLive();problem("Gemini Live başlatılamadı.");}
    }
    private void executeLiveLocal(String cmd){
        GeminiLive session=live;
        if(session==null||!liveSurfaceVisible()||screenBusy||captureHidden)return;
        session.localCommandFeedback();closeCards();
        if(KarargahCommand.open(cmd)){KarargahActivity.open(this);return;}
        if(NavigationCommand.parse(cmd)!=null){openNavigation(cmd);return;}
        UpdateReviewSpec.Scope scope=UpdateReviewSpec.parse(cmd);
        if(scope!=null){requestUpdateReview(scope,session);return;}
        ReminderCommand reminder=ReminderCommand.parse(cmd,java.time.LocalDateTime.now());
        if(reminder!=null){handleReminder(reminder,session);return;}
        Memory memory=Memory.parse(cmd);
        if(memory!=null){
            String reply=Lab.remember(this,memory);
            if(memory.kind!=Memory.Kind.LIST)toast(reply);
            // Notes are read by Android's voice with the mic paused, so they are not sent to Google.
            voice.stopSpeech();localFeedbackSpeech=true;session.pauseForLocalScreenshot(true);voice.speak(reply);
            return;
        }
        CalendarCommand calendar=CalendarCommand.parse(cmd,java.time.LocalDateTime.now());
        if(calendar!=null){
            CalendarAccess.Reply reply=CalendarAccess.run(this,calendar);
            if(!reply.secret)toast(reply.text);
            askCalendar(calendar);
            // Android's voice with the mic paused: event titles never reach Google and are never heard as a command.
            voice.stopSpeech();localFeedbackSpeech=true;session.pauseForLocalScreenshot(true);voice.speak(reply.text);
            return;
        }
        ScreenCommand screen=ScreenCommand.parse(cmd);
        if(screen!=null){
            AnitaScreen access=AnitaScreen.active;
            if(access==null){toast("ANITA’da Ekran komutları iznini aç.");return;}
            screenBusy=true;refreshWake();
            access.run(screen,new AnitaScreen.Client(){
                @Override public boolean canAct(){
                    return live==session&&!closed&&!labVisible&&liveSurfaceVisible();
                }
                @Override public void hideForScreenshot(boolean hide){
                    if(live!=session||closed)return;
                    if(hide&&!screen.inMemory())session.pauseForLocalScreenshot(true);
                    captureHidden=hide;hideCards(hide);
                    if(avatar!=null)avatar.setVisibility(hide||labVisible?View.GONE:View.VISIBLE);
                    if(!hide&&!screen.inMemory())session.pauseForLocalScreenshot(false);
                    refreshWake();
                }
                @Override public void done(String message){
                    captureHidden=false;screenBusy=false;hideCards(false);
                    if(avatar!=null&&!closed&&!labVisible)avatar.setVisibility(View.VISIBLE);
                    if(live==session){if(!screen.inMemory())session.pauseForLocalScreenshot(false);if(message!=null)toast(message);}
                    refreshWake();
                }
                @Override public void image(byte[] jpeg){lookLive(session,jpeg,screen==ScreenCommand.TRANSLATE);}
            });
            return;
        }
        SystemCommand system=SystemCommand.parse(cmd);
        if(system!=null){
            if(system.kind==SystemCommand.Kind.BRIGHT_PERMISSION||system.kind==SystemCommand.Kind.INVALID_PERCENT)return;
            TabletSystem.Result result=TabletSystem.run(this,system);
            if(result.text!=null){toast(result.text);if(system.kind==SystemCommand.Kind.BATTERY||system.kind==SystemCommand.Kind.STORAGE)session.speakLocalInfo(result.text);}
            return;
        }
        VoiceCommand app=VoiceCommand.parse(cmd);
        if(app!=null&&(app.kind==VoiceCommand.Kind.OPEN||app.kind==VoiceCommand.Kind.APP_SEARCH)){
            TabletActions.Result result=TabletActions.run(this,app);
            if(result!=null&&result.message!=null)toast(result.message);
        }
    }
    /** Only an activity can ask for a permission, so the app is opened for it. */
    private void requestUpdateReview(UpdateReviewSpec.Scope scope,GeminiLive session){
        if(reviewBusy){toast("Güncelleme incelemesi zaten sürüyor.");return;}
        if(!geminiOn){toast("Güncelleme modu için ANITA’da Gemini’yi aç.");return;}
        if(!cardAllowed())return;
        reviewBusy=true;final int turn=session==null?0:session.speechCount();final GeminiChat.Model model=lookModel;
        toast("Güncelleme modu · Public GitHub kaynakları okunuyor. Seçili Gemini kotası kullanılır.");
        new Thread(()->{
            UpdateReview.Report report=null;String failure=null;
            try{report=UpdateReview.run(scope,model,keys.read());}
            catch(UpdateReview.ReviewException|GeminiChat.ChatException ex){failure=ex.getMessage();}
            catch(Exception ex){failure="Kod incelemesi tamamlanamadı. Bağlantıyı ve Gemini anahtarını kontrol et.";}
            final UpdateReview.Report result=report;final String error=failure;
            main.post(()->{
                reviewBusy=false;if(closed||!cardAllowed()||!geminiOn)return;
                if(error!=null){toast(error);return;}
                HoloCard[] card=new HoloCard[1];
                try{card[0]=PromptCard.view(overlayContext,"pen","Güncelleme Modu",result.card,()->closeCard(card[0]));addCard(card[0],null,"ANITA Güncelleme");}
                catch(RuntimeException ex){closeCard(card[0]);toast("Güncelleme kartı açılamadı.");return;}
                if(session!=null&&session==live&&!livePaused&&session.factCurrent(turn)){
                    voice.stopSpeech();localFeedbackSpeech=true;session.pauseForLocalScreenshot(true);voice.speak(result.speech);
                }else if(session==null&&live==null&&!livePaused&&!voice.isListening())voice.speak(result.speech);
            });
        },"AnitaUpdateReview").start();
    }
    private void handleReminder(ReminderCommand command,GeminiLive session){
        ReminderAccess.Reply result=ReminderAccess.run(this,command);
        if(!result.secret)toast(result.text);
        if(result.setup){
            try{startActivity(new Intent(this,Lab.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP).putExtra(ReminderAccess.SETUP,true));}
            catch(RuntimeException ignored){toast("ANITA ana ekranında hatırlatıcı ayarları de.");}
            return;
        }
        if(session!=null){voice.stopSpeech();localFeedbackSpeech=true;session.pauseForLocalScreenshot(true);}
        voice.speak(result.text);
    }
    private void askCalendar(CalendarCommand command){
        if(command.kind!=CalendarCommand.Kind.READ||CalendarAccess.allowed(this))return;
        startActivity(new Intent(this,Lab.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra(Lab.ASK_CALENDAR,true));
    }
    private void finishLocalFeedback(){if(!localFeedbackSpeech)return;localFeedbackSpeech=false;if(live!=null&&!livePaused&&!screenBusy)live.pauseForLocalScreenshot(false);}
    private void pauseLive(){
        if(live==null||livePaused)return;
        livePaused=true;resumePending=false;resumeHandle=live.resumeHandle();commandAfterLive=null;
        live.close();if(localFeedbackSpeech){localFeedbackSpeech=false;voice.stopSpeech();}idle();liveNotification(false);toast("Canlı sohbet duraklatıldı. Devam etmek için Anita de veya avatara dokun.");
    }
    private void stopLive(){
        liveGeneration++;liveStarting=false;livePaused=false;resumePending=false;resumeHandle=null;commandAfterLive=null;if(localFeedbackSpeech){localFeedbackSpeech=false;voice.stopSpeech();}
        if(live!=null)live.close();else{liveNotification(false);if(!closed)idle();refreshWake();}
    }
    @Override public void onDestroy(){
        closed=true;removePen();closeCards();stopLive();generation++;if(handoff!=null)handoff.close();if(wake!=null)wake.close();main.removeCallbacksAndMessages(null);
        if(AnitaScreen.active!=null)AnitaScreen.active.cancel();
        if(voice!=null)voice.close();
        
        if(registered)unregisterReceiver(off);
        removeAnimated();
        if(avatar!=null){try{window.removeViewImmediate(avatar);}catch(RuntimeException ignored){}avatar=null;}
        if(active==this)active=null;
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}
