package com.white.anita;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.webkit.*;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.concurrent.*;
import org.json.JSONObject;

/** Local-only optional command center. The WebView receives aggregate values and fixed actions only. */
public final class KarargahActivity extends Activity {
 private static final String HOME="https://appassets.androidplatform.net/";
 private static final int CALENDAR_REQUEST=39,HQ_MIC=40;
 private final Handler main=new Handler(Looper.getMainLooper());
 private final ExecutorService reader=Executors.newSingleThreadExecutor(), review=Executors.newSingleThreadExecutor();
 private WebView page;
 private boolean resumed,closed,loading,reviewing,awaitingFloat;
 private long hqOwner,requestStarted;
 private String lastPhase="";
 private static final long START_TIMEOUT=7000;
 private final Runnable liveTick=this::tickLive;
 private final Runnable tick=()->refresh();
 static void open(Context c){
  try{c.startActivity(new Intent(c,KarargahActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
  catch(RuntimeException e){Toast.makeText(c,"Karargâh açılamadı.",Toast.LENGTH_SHORT).show();}
 }
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  getWindow().setStatusBarColor(0xff08121d);getWindow().setNavigationBarColor(0xff08121d);
  page=new WebView(this);page.setBackgroundColor(0xff08121d);
  android.widget.FrameLayout root=new android.widget.FrameLayout(this);root.addView(page);
  if(Build.VERSION.SDK_INT>=35){
   getWindow().setDecorFitsSystemWindows(false);
   root.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});
  }
  WebSettings s=page.getSettings();s.setJavaScriptEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setBlockNetworkLoads(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  page.addJavascriptInterface(new Bridge(),"KarargahNative");
  page.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest r){return true;}
   @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest r){
    String url=r.getUrl().toString();
    try{
     if(url.equals(HOME+"karargah.html"))return new WebResourceResponse("text/html","UTF-8",getAssets().open("karargah.html"));
     if(url.equals(HOME+"karargah-deck.webp"))return new WebResourceResponse("image/webp",null,getAssets().open("karargah-deck.webp"));
     if(url.equals(HOME+"tul-overlay.webp"))return new WebResourceResponse("image/webp",null,getAssets().open("tul-overlay.webp"));
     if(url.equals(HOME+"tul-human.webp"))return new WebResourceResponse("image/webp",null,getAssets().open("tul-human.webp"));
    }catch(IOException ignored){}
    return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
   }
   @Override public void onPageFinished(WebView view,String url){if(url.equals(HOME+"karargah.html")){lastPhase="";refresh();tickLive();}}
  });
  setContentView(root);page.loadUrl(HOME+"karargah.html");
 }
 public final class Bridge{
  @JavascriptInterface public void action(String action){runOnUiThread(()->act(action));}
 }
 @Override protected void onResume(){super.onResume();resumed=true;page.onResume();ReminderAccess.restore(this);refresh();lastPhase="";tickLive();}
 @Override protected void onPause(){resumed=false;if(awaitingFloat){awaitingFloat=false;stopOwnFloat();}main.removeCallbacks(tick);main.removeCallbacks(liveTick);page.onPause();super.onPause();}
 @Override protected void onDestroy(){closed=true;resumed=false;awaitingFloat=false;if(isFinishing())stopOwnFloat();main.removeCallbacksAndMessages(null);reader.shutdownNow();review.shutdownNow();page.removeJavascriptInterface("KarargahNative");page.destroy();super.onDestroy();}
 private void stopOwnFloat(){
  if(hqOwner==0)return;
  if(!AnitaFloat.stopHqOwned(hqOwner)&&AnitaFloat.active==null)stopService(new Intent(this,AnitaFloat.class));
  hqOwner=0;
 }
 private void tickLive(){
  main.removeCallbacks(liveTick);if(closed||!resumed)return;
  if(awaitingFloat){
   if(android.os.SystemClock.elapsedRealtime()-requestStarted>START_TIMEOUT){awaitingFloat=false;stopOwnFloat();toast("Canlı sohbet başlatılamadı. İzinleri kontrol edip yeniden dene.");}
   else if(AnitaFloat.active!=null&&AnitaFloat.hqBegin())awaitingFloat=false;
  }
  String phase=awaitingFloat?"connecting":AnitaFloat.hqPhase().name().toLowerCase(Locale.ROOT);
  if(!phase.equals(lastPhase)){lastPhase=phase;page.evaluateJavascript("window.hqLive&&window.hqLive("+JSONObject.quote(phase)+")",null);}
  main.postDelayed(liveTick,250);
 }
 private void hqLiveAction(){
  if(!resumed||closed)return;
  if(awaitingFloat){awaitingFloat=false;stopOwnFloat();lastPhase="";tickLive();return;}
  KarargahLiveControl.Phase phase=AnitaFloat.hqPhase();
  if(phase!=KarargahLiveControl.Phase.OFF){
   if(!AnitaFloat.hqToggleLive())toast("ANITA şu anda başka bir işlem yapıyor veya mikrofon hazır değil.");
   lastPhase="";tickLive();return;
  }
  SharedPreferences cfg=getSharedPreferences("gemini_settings",MODE_PRIVATE);
  if(!cfg.getBoolean("gemini_on",false)||!new GeminiKeyStore(this).hasKey()){toast("Önce ANITA ana ekranındaki Gemini ayarlarından bağlantıyı aç.");return;}
  if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},HQ_MIC);return;}
  if(!Settings.canDrawOverlays(this)){
   new AlertDialog.Builder(this).setTitle("Yüzen ANITA izni").setMessage("Karargâh, aynı Live motorunu kullanmak için Android'in diğer uygulamaların üzerinde gösterme iznine ihtiyaç duyar. İzni açıp yeniden dene.")
    .setNegativeButton("Vazgeç",null).setPositiveButton("Ayarlar",(d,w)->{
      try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));}catch(RuntimeException e){toast("Android uygulama ayarlarından izni aç.");}
     }).show();return;
  }
  android.widget.CheckBox research=new android.widget.CheckBox(this);
  research.setText("Live internet araştırması (Google Search)");research.setChecked(false);
  android.widget.CheckBox wake=new android.widget.CheckBox(this);wake.setText("Duraklatınca Anita diyerek yeniden uyandır (cihaz içi)");wake.setChecked(true);
  android.widget.LinearLayout options=new android.widget.LinearLayout(this);options.setOrientation(android.widget.LinearLayout.VERTICAL);
  int pad=(int)(18*getResources().getDisplayMetrics().density);options.setPadding(pad,0,pad,0);options.addView(research);options.addView(wake);
  String selected=GeminiLive.savedModel(cfg.getString("selected_live_model",null));
  new AlertDialog.Builder(this).setTitle("Karargâh · "+GeminiLive.modelLabel(selected))
   .setMessage("Canlı sohbeti başlatınca mikrofon sesi Google Gemini Live'a gider. Mevcut Gemini kotası kullanılır; 60 saniye sessizlikte duraklar. Karargâh aynı Yüzen ANITA motorunu kullanır. Yeni açılan yüzen oturum Karargâhı kapattığında kapanır. Ücretli modele otomatik geçilmez.")
   .setView(options).setNegativeButton("Vazgeç",null).setPositiveButton("Canlı sohbeti başlat",(d,w)->startHqLive(cfg,selected,research.isChecked(),wake.isChecked())).show();
 }
 private void startHqLive(SharedPreferences cfg,String model,boolean research,boolean wake){
  if(!resumed||closed)return;if(AnitaFloat.labVisible){toast("Ana ekranın mikrofonu kapanıyor. Biraz sonra tekrar dene.");return;}
  if(AnitaFloat.active!=null){
   if(!AnitaFloat.hqEnableExisting(research,model))toast("Mevcut ANITA oturumu henüz hazır değil.");
   lastPhase="";tickLive();return;
  }
  try{
   hqOwner=android.os.SystemClock.elapsedRealtimeNanos();
   Intent i=AnitaFloat.enable(this,GeminiChat.Model.saved(cfg.getString("selected_model",null)),false,true,wake,true,research,model,false,false).putExtra("hqOwner",hqOwner);
   startForegroundService(i);awaitingFloat=true;requestStarted=android.os.SystemClock.elapsedRealtime();lastPhase="";tickLive();
  }catch(RuntimeException e){awaitingFloat=false;stopOwnFloat();toast("Canlı sohbet başlatılamadı. İzinleri kontrol et.");}
 }
 private void refresh(){
  if(!resumed||closed||loading)return;
  main.removeCallbacks(tick);loading=true;
  final String voice=AnitaFloat.hqVoiceStatus(), research=AnitaFloat.hqResearchStatus();
  reader.execute(()->{
   JSONObject data=snapshot(voice,research);
   main.post(()->{
    loading=false;
    if(closed||!resumed)return;
    page.evaluateJavascript("window.hqReceive&&window.hqReceive("+JSONObject.quote(data.toString())+")",null);
    main.postDelayed(tick,5000);
   });
  });
 }
 private JSONObject snapshot(String voice,String research){
  JSONObject d=new JSONObject();
  try{
   d.put("actual",true);d.put("voice",voice);d.put("research",research);
   d.put("version",getPackageManager().getPackageInfo(getPackageName(),0).versionName);d.put("source",UpdateReviewSpec.validSha(UpdateBuildSource.SHA)?UpdateBuildSource.SHA.substring(0,10):"Doğrulanmadı");
   d.put("device",Build.MANUFACTURER+" "+Build.MODEL);
   d.put("palette",getSharedPreferences("anita_appearance",MODE_PRIVATE).getString("avatarPalette","white"));
   BatteryManager bm=getSystemService(BatteryManager.class);
   if(bm!=null){int level=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);if(level>=0&&level<=100)d.put("battery",level);d.put("charging",bm.isCharging());}
   AudioManager am=getSystemService(AudioManager.class);
   if(am!=null&&am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)>0)d.put("volume",Math.round(100f*am.getStreamVolume(AudioManager.STREAM_MUSIC)/am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)));
   int mode=Settings.System.getInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS_MODE,-1);
   int bright=Settings.System.getInt(getContentResolver(),Settings.System.SCREEN_BRIGHTNESS,-1);
   if(mode==Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC)d.put("autoBrightness",true);
   else if(bright>=0&&bright<=255)d.put("brightness",Math.round(bright*100f/255));
   StatFs stat=new StatFs(Environment.getDataDirectory().getPath());d.put("storage",stat.getAvailableBytes()/1e9);
   d.put("screenPermission",AnitaScreen.active!=null);d.put("brightnessPermission",Settings.System.canWrite(this));
   d.put("reminders",ReminderAccess.pendingCount(this));d.put("alarmReady",ReminderAccess.notifications(this)&&ReminderAccess.exact(this));
   d.put("calendarAllowed",CalendarAccess.allowed(this));int count=CalendarAccess.countToday(this);if(count>=0)d.put("calendar",count);
   // Up to three user-visible entries remain in the offline WebView; no prompt or transmission.
   org.json.JSONArray reminders=new org.json.JSONArray(), calendar=new org.json.JSONArray();
   java.time.format.DateTimeFormatter fmt=java.time.format.DateTimeFormatter.ofPattern("dd MMM HH:mm",Locale.forLanguageTag("tr-TR"));
   for(ReminderRecord r:ReminderAccess.pendingPreview(this)){
    String when=fmt.format(java.time.Instant.ofEpochMilli(r.when).atZone(java.time.ZoneId.systemDefault()));
    reminders.put(new JSONObject().put("title",r.title).put("time",when));
   }
   if(count>=0)for(CalendarCommand.Event e:CalendarAccess.todayPreview(this)){
    String when=e.minute<0?"Tüm gün":String.format(Locale.ROOT,"%02d:%02d",e.minute/60,e.minute%60);
    calendar.put(new JSONObject().put("title",e.title==null||e.title.trim().isEmpty()?"Başlıksız etkinlik":e.title).put("time",when));
   }
   d.put("reminderRows",reminders);d.put("calendarRows",calendar);
   d.put("memory",Lab.notes(this).size());d.put("memoryCapacity",Memory.MAX_NOTES);
   SharedPreferences cfg=getSharedPreferences("gemini_settings",MODE_PRIVATE);
   boolean enabled=cfg.getBoolean("gemini_on",false)&&new GeminiKeyStore(this).hasKey();d.put("geminiEnabled",enabled);
   d.put("model",enabled?GeminiChat.Model.saved(cfg.getString("selected_model",null)).label:"Kapalı");
  }catch(Exception ignored){} // Missing values remain unavailable, not fabricated.
  return d;
 }
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 private void textDialog(String title,String text,boolean copy){
  if(!resumed||closed)return;
  AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(title).setMessage(text).setPositiveButton("Kapat",null);
  if(copy)b.setNeutralButton("Kopyala",(x,y)->{
   ClipboardManager c=getSystemService(ClipboardManager.class);if(c!=null)c.setPrimaryClip(ClipData.newPlainText(title,text));toast("Kopyalandı.");
  });
  AlertDialog dialog=b.create();dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);dialog.show();
 }
 private void act(String action){
  if(!resumed||closed||action==null||action.length()>30)return;
  switch(action){
   case "close":finish();return;
   case "refresh":refresh();return;
   case "live":hqLiveAction();return;
   case "assistant":startActivity(new Intent(this,Lab.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP));finish();return;
   case "maps":if(!TabletActions.openNavigation(this,"Harita"))toast("Google Haritalar açılamadı.");return;
   case "reminders":ReminderAccess.showSetup(this);return;
   case "calendar":
    if(!CalendarAccess.allowed(this)){requestPermissions(new String[]{CalendarAccess.PERMISSION},CALENDAR_REQUEST);return;}
    if(loading){toast("Bilgiler yenileniyor; tekrar dokun.");return;}
    loading=true;reader.execute(()->{
     CalendarAccess.Reply r=CalendarAccess.run(this,CalendarCommand.parse("Bugün takvimimde ne var",LocalDateTime.now()));
     main.post(()->{loading=false;if(resumed&&!closed){textDialog("Bugünkü takvim",r.text,false);refresh();}});
    });return;
   case "memory":
    java.util.List<String> notes=Lab.notes(this);textDialog("Yerel hafıza",notes.isEmpty()?"Henüz kayıtlı not yok.":String.join("\n\n",notes),false);return;
   case "darken": system("karart");return;
   case "brighten":system("parlat");return;
   case "quiet":system("sesi kıs");return;
   case "loud":system("sesi fulle");return;
   case "review":
    if(reviewing){toast("İnceleme sürüyor.");return;}
    new AlertDialog.Builder(this).setTitle("Güncelleme Modu").setMessage("Bu APK'nın sabitlenmiş public GitHub kaynakları seçili Gemini modeline gönderilir. Mevcut Gemini kotası kullanılır; GitHub'a yazma yapılmaz.").setNegativeButton("Vazgeç",null).setPositiveButton("İncele",(d,w)->reviewCode()).show();return;
   default:return;
  }
 }
 private void system(String text){
  SystemCommand cmd=SystemCommand.parse(text);if(cmd==null)return;
  TabletSystem.Result r=TabletSystem.run(this,cmd);if(r.text!=null)toast(r.text);main.postDelayed(this::refresh,350);
 }
 private void reviewCode(){
  if(reviewing||closed||!resumed)return;
  SharedPreferences cfg=getSharedPreferences("gemini_settings",MODE_PRIVATE);
  if(!cfg.getBoolean("gemini_on",false)||!new GeminiKeyStore(this).hasKey()){toast("Önce ANITA'nın Gemini ayarını aç.");return;}
  reviewing=true;toast("Public kaynaklar okunuyor. Biraz bekle.");
  GeminiChat.Model model=GeminiChat.Model.saved(cfg.getString("selected_model",null));
  review.execute(()->{
   String report;
   try{report=UpdateReview.run(UpdateReviewSpec.Scope.GENERAL,model,new GeminiKeyStore(this).read()).card;}
   catch(UpdateReview.ReviewException|GeminiChat.ChatException e){report=e.getMessage();}
   catch(Exception e){report="İnceleme tamamlanamadı. İnternet bağlantısını ve Gemini ayarını kontrol et.";}
   final String result=report;main.post(()->{reviewing=false;if(resumed&&!closed)textDialog("Güncelleme Modu",result,true);});
  });
 }
 @Override public void onRequestPermissionsResult(int code,String[] names,int[] results){
  super.onRequestPermissionsResult(code,names,results);
  if(code==HQ_MIC){toast(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED?"Mikrofon izni açık. Live düğmesine tekrar dokun.":"Mikrofon izni verilmedi.");return;}
  if(code==ReminderAccess.REQUEST_NOTIFICATION){ReminderAccess.restore(this);refresh();return;}
  if(code==CALENDAR_REQUEST){toast(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED?"Takvim izni açık. Tekrar dokun.":"Takvim izni verilmedi.");refresh();}
 }
}
