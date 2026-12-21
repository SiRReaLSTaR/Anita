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
    static void inLab(boolean shown){
        labVisible=shown;
        if(active!=null)active.visibility();
    }
    private static final int ID=47;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
    private final org.json.JSONArray history=new org.json.JSONArray();
    private WindowManager window;
    private WindowManager.LayoutParams lp;
    private FrameLayout avatar;
    private WebView animated;
    private ImageView still;
    private View indicator;
    private boolean animatedReady;
    private boolean captureHidden;
    private String motion="idle";
    private AnitaVoice voice;
    private AnitaWake wake;
    private boolean wakeTurn,manualPending;
    private Notification.Builder persistentNotification;
    private GeminiKeyStore keys;
    private GeminiChat.Model model;
    private boolean allowSystem,systemOnly,geminiOn,busy,registered,closed;
    private int generation,side,startX,startY,slop;
    private float downX,downY;
    private boolean moved,held;
    private final Runnable permissionCheck=new Runnable(){
        @Override public void run(){
            if(closed)return;
            if(!Settings.canDrawOverlays(AnitaFloat.this)){stopSelf();return;}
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
    static Intent enable(Context c,GeminiChat.Model model,boolean system,boolean gemini,boolean wake){
        return new Intent(c,AnitaFloat.class).putExtra("model",model.id).putExtra("system",system).putExtra("gemini",gemini).putExtra("wake",wake);
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null||STOP.equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
        if(active==this)return START_NOT_STICKY;
        String stage="Y01";
        try{
            NotificationManager manager=getSystemService(NotificationManager.class);
            manager.createNotificationChannel(new NotificationChannel("anita_floating","Yüzen ANITA",NotificationManager.IMPORTANCE_LOW));
            PendingIntent stop=PendingIntent.getService(this,0,new Intent(this,AnitaFloat.class).setAction(STOP),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,Lab.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP|Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
            boolean requestedWake=intent.getBooleanExtra("wake",false)&&Build.VERSION.SDK_INT>=31;
            persistentNotification=new Notification.Builder(this,"anita_floating")
                .setOnlyAlertOnce(true).setContentTitle("Yüzen ANITA açık").setContentText(requestedWake?"Cihaz içi uyandırma seçildi · en fazla 30 dk":"Mikrofon yalnızca avatara dokununca açılır.")
                .setSmallIcon(R.drawable.mark).setOngoing(true).setContentIntent(open)
                .addAction(new Notification.Action.Builder(null,"Kapat",stop).build());
            Notification notification=persistentNotification.build();
            if(Build.VERSION.SDK_INT>=29)startForeground(ID,notification,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE);
            else startForeground(ID,notification);
            if(!Settings.canDrawOverlays(this)||checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
                stopSelf();return START_NOT_STICKY;
            }
            allowSystem=intent.getBooleanExtra("system",false);
            geminiOn=intent.getBooleanExtra("gemini",false);
            model=GeminiChat.Model.saved(intent.getStringExtra("model"));
            keys=new GeminiKeyStore(this);
            voice=new AnitaVoice(this,this);
            if(requestedWake)wake=new AnitaWake(this,new AnitaWake.Client(){
                @Override public boolean eligible(){return wakeEligible();}
                @Override public void awake(){
                    if(!wakeEligible())return;
                    wakeTurn=true;
                    stateUi("Adımı duydum, mikrofon hazırlanıyor",0xffffcf89);
                    main.postDelayed(wakeCommand,MicHandoff.FROM_WAKE_MS);
                }
                @Override public void stopped(String reason){
                    if(persistentNotification!=null&&!closed){
                        try{
                            getSystemService(NotificationManager.class).notify(ID,persistentNotification.setContentText(reason)
                                .build());
                        }catch(RuntimeException ignored){}
                    }
                    idle();
                }
            });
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
        window=ctx.getSystemService(WindowManager.class);
        avatar=new FrameLayout(ctx){
            @Override public boolean onInterceptTouchEvent(MotionEvent e){return true;}
        };
        side=dp(130);
        still=new ImageView(ctx);
        still.setScaleType(ImageView.ScaleType.FIT_CENTER);
        try(java.io.InputStream source=getAssets().open("tul-overlay.webp")){
            still.setImageBitmap(BitmapFactory.decodeStream(source));
        }catch(java.io.IOException e){throw new IllegalStateException("Tül texture unavailable",e);}
        avatar.addView(still,new FrameLayout.LayoutParams(-1,-1));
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
        if(avatar!=null)main.post(()->{if(avatar!=null){placeFromPrefs();position();}});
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
                if(moved){int[] r=room();prefs().edit().putFloat("x",FloatPosition.fraction(lp.x,r[0])).putFloat("y",FloatPosition.fraction(lp.y,r[1])).apply();}
                else if(!held)v.performClick();
                return true;
            case MotionEvent.ACTION_POINTER_DOWN:
                main.removeCallbacks(hold);held=true;return true;
            case MotionEvent.ACTION_CANCEL:
                main.removeCallbacks(hold);return true;
            default:return true;
        }
    }
    private void visibility(){
        if(avatar==null||closed)return;
        main.removeCallbacks(hold);
        if(labVisible){
            main.removeCallbacks(manualCommand);manualPending=false;
            main.removeCallbacks(wakeCommand);wakeTurn=false;
            if(wake!=null)wake.pause();
            if(AnitaScreen.active!=null)AnitaScreen.active.cancel();
            generation++;busy=false;voice.cancelListening();voice.stopSpeech();
        }
        avatar.setVisibility(labVisible||captureHidden?View.GONE:View.VISIBLE);
        if(animated!=null){
            if(labVisible){avatarEvent("visible","false");animated.onPause();}
            else{animated.onResume();avatarEvent("visible","true");}
        }
        idle();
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
    private void idle(){
        motion="idle";avatarEvent("voice",motion);stateUi(wake!=null&&wake.enabled()?"Anita de veya dokun":"Dokun ve konuş. Taşımak için sürükle, kapatmak için basılı tut.",0xffa6d7fa);
        if(wake!=null)wake.arm();
    }
    private boolean wakeEligible(){
        return !closed&&!labVisible&&!captureHidden&&!busy&&!wakeTurn&&!manualPending&&avatar!=null&&voice!=null
            &&avatar.isShown()&&avatar.getWindowVisibility()==View.VISIBLE
            &&!voice.isListening()&&!voice.isSpeaking()
            &&(AnitaScreen.active==null||!AnitaScreen.active.running())
            &&Settings.canDrawOverlays(this)&&getSystemService(PowerManager.class).isInteractive()
            &&!getSystemService(KeyguardManager.class).isKeyguardLocked()
            &&checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==android.content.pm.PackageManager.PERMISSION_GRANTED;
    }
    private final Runnable wakeCommand=()->{
        if(closed||labVisible||!wakeTurn||captureHidden||avatar==null||!avatar.isShown()){
            wakeTurn=false;return;
        }
        voice.listenOnDeviceQuiet();
    };
    private void toast(String s){
        if(!closed)Toast.makeText(this,s,Toast.LENGTH_SHORT).show();
    }
    private final Runnable manualCommand=this::startManual;
    private void startManual(){
        manualPending=false;
        if(closed||labVisible||captureHidden||avatar==null||!avatar.isShown()||
            !Settings.canDrawOverlays(this)||getSystemService(KeyguardManager.class).isKeyguardLocked()){idle();return;}
        if(!systemOnly&&voice.canListenOnDevice()){voice.listenOnDevice();return;}
        if(allowSystem&&SpeechRecognizer.isRecognitionAvailable(this)){systemOnly=true;voice.listen(false);return;}
        problem("Cihaz içi Türkçe tanıma yok. ANITA’da ses ayarını kontrol et.");
    }
    private void tap(){
        if(closed||labVisible||!Settings.canDrawOverlays(this))return;
        MicHandoff.Tap action=MicHandoff.route(manualPending,voice.isListening(),wakeTurn);
        if(action==MicHandoff.Tap.KEEP_PENDING)return;
        main.removeCallbacks(wakeCommand);
        if(wake!=null)wake.pause();
        if(AnitaScreen.active!=null&&AnitaScreen.active.running()){AnitaScreen.active.cancel();return;}
        if(action==MicHandoff.Tap.STOP){voice.cancelListening();return;}
        if(busy){toast("ANITA yanıt hazırlıyor.");return;}
        if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){stopSelf();return;}
        // Claim the microphone before releasing the previous recognizer. Any idle callback
        // during release sees the pending manual turn and cannot schedule background wake.
        manualPending=true;
        wakeTurn=false;
        if(voice.isListening())voice.cancelListening();
        if(voice.isSpeaking())voice.stopSpeech();
        stateUi("Mikrofon hazırlanıyor",0xffffcf89);
        if(wake!=null||action==MicHandoff.Tap.TAKE_OVER)main.postDelayed(manualCommand,MicHandoff.FROM_WAKE_MS);
        else startManual();
    }
    @Override public void state(String s){
        if(!"idle".equals(s)&&wake!=null)wake.pause();
        if("idle".equals(s)&&!voice.isListening())wakeTurn=false;
        motion=s;avatarEvent("voice",s);
        switch(s){
            case "starting":stateUi("Mikrofon hazırlanıyor",0xffffcf89);break;
            case "listening":stateUi("Dinliyorum",0xff65f6ba);break;
            case "processing":stateUi("İşliyorum",0xffffcf89);break;
            case "speaking":stateUi("Konuşuyorum",0xffcbb5ff);break;
            case "idle":if(!busy&&!manualPending&&!voice.isListening())idle();break;
        }
    }
    @Override public void problem(String s){if(!busy)idle();toast(s);}
    @Override public void systemFallback(){
        if(allowSystem&&!systemOnly&&SpeechRecognizer.isRecognitionAvailable(this)){
            systemOnly=true;
            // Require another deliberate tap; the on-device attempt might already have heard speech.
            problem("Cihaz içi tanıma yok. Sistem sesiyle denemek için tekrar dokun.");
        }else problem("Türkçe tanıma başlatılamadı. ANITA’da ses ayarını kontrol et.");
    }
    @Override public void transcript(String value){
        if(closed||labVisible||busy||avatar==null||avatar.getWindowVisibility()!=View.VISIBLE
           ||!Settings.canDrawOverlays(this))return;
        wakeTurn=false;
        if(wake!=null)wake.pause();
        ScreenCommand screen=ScreenCommand.parse(value);
        if(screen!=null){
            AnitaScreen access=AnitaScreen.active;
            if(access==null){problem("ANITA’da Ekran komutları iznini aç.");return;}
            stateUi("Ekran komutu uygulanıyor",0xffffcf89);
            access.run(screen,new AnitaScreen.Client(){
                @Override public boolean canAct(){
                    return !closed&&!labVisible&&avatar!=null&&Settings.canDrawOverlays(AnitaFloat.this)
                        &&(captureHidden||avatar.getWindowVisibility()==View.VISIBLE);
                }
                @Override public void hideForScreenshot(boolean hide){
                    captureHidden=hide;
                    if(!closed&&avatar!=null)avatar.setVisibility(hide||labVisible?View.GONE:View.VISIBLE);
                }
                @Override public void done(String message){
                    if(!closed){if(message!=null)problem(message);else idle();}
                }
            });
            return;
        }
        VoiceCommand command=VoiceCommand.parse(value);
        if(command!=null){
            TabletActions.Result result=TabletActions.run(this,command);
            if(result!=null){
                if(result.success){idle();}
                else{problem(result.message);voice.speak("Uygulamayı açamadım. ANITA’daki Uygulamalar listesine bak.");}
                return;
            }
        }
        if(!geminiOn){problem("Uygulama açabilirim. Sohbet için ANITA’da Gemini’yi aç.");return;}
        avatarEvent("heard",value);motion="processing";avatarEvent("voice",motion);
        busy=true;stateUi("Yanıt hazırlanıyor",0xffffcf89);
        final int ticket=++generation;
        final String snapshot=history.toString();
        worker.execute(()->{
            GeminiChat.Reply result=null;String error=null;
            try{
                String key=keys.read();
                if(key==null)throw new GeminiChat.ChatException("Gemini anahtarını ANITA’da kaydet.");
                result=GeminiChat.send(model,key,new org.json.JSONArray(snapshot),value);
            }catch(GeminiChat.ChatException e){error=e.getMessage();}
            catch(Exception e){error="Yanıt alınamadı. Bağlantıyı kontrol et ve yeniden konuş.";}
            final GeminiChat.Reply reply=result;final String issue=error;
            main.post(()->{
                if(closed||ticket!=generation||labVisible)return;
                busy=false;
                if(issue!=null){problem(issue);return;}
                try{
                    history.put(GeminiChat.turn("user",value));history.put(reply.modelTurn);
                    while(history.length()>GeminiChat.HISTORY){history.remove(0);history.remove(0);}
                }catch(org.json.JSONException e){while(history.length()>0)history.remove(history.length()-1);}
                stateUi("Yanıt seslendiriliyor",0xffcbb5ff);
                voice.speak(reply.text);
            });
        });
    }
    @Override public void onDestroy(){
        closed=true;generation++;main.removeCallbacksAndMessages(null);
        if(AnitaScreen.active!=null)AnitaScreen.active.cancel();
        if(wake!=null)wake.close();
        if(voice!=null)voice.close();
        worker.shutdownNow();
        if(registered)unregisterReceiver(off);
        removeAnimated();
        if(avatar!=null){try{window.removeViewImmediate(avatar);}catch(RuntimeException ignored){}avatar=null;}
        if(active==this)active=null;
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}
