package com.white.anita;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import java.io.*;
import java.util.Arrays;

public final class Lab extends Activity {
 private static final String HOME="https://appassets.androidplatform.net/";
 private static final String MIC=android.Manifest.permission.RECORD_AUDIO;
 private WebView page;
 private PermissionRequest mic;
 private ValueCallback<Uri[]> files;
 private boolean requesting;
 private GeminiKeyStore geminiKeys;
 private AnitaVoice voice;
 private GeminiLive live;
 private VoicePreview voicePreview;
 private GeminiLive reminderSpeechSession;
 private boolean foreground,systemRecognition,voicePermissionPending,voiceNoticeSeen;
 private static final int VOICE_MIC=12,VOICE_SYSTEM=13,FLOAT_MIC=14,CALENDAR=16;
 static final String ASK_CALENDAR="askCalendar";
 private GeminiChat.Model geminiModel;
 private android.content.SharedPreferences geminiConfig;
 private final java.util.concurrent.ExecutorService geminiWorker=java.util.concurrent.Executors.newSingleThreadExecutor();
 private final org.json.JSONArray geminiHistory=new org.json.JSONArray();
 private boolean geminiOn,geminiBusy,closed,reviewBusy;
 private android.app.AlertDialog geminiDialog;
 private static final String GEMINI_CONSENT=
    "Yazılı ve Konuş düğmeli sohbette yalnızca metin (yazdığın veya sesinden tanınan) ve en son Gemini mesajları Google’a gider. " +
    "Gemini Live’ı ayrıca başlatırsan mikrofon sesin, Live açık kaldığı sürece Google’a gönderilir; 60 saniye sessizlikte mikrofon kapanır. " +
    "Yerel notlar ve dosyalar gönderilmez. Gemini’yi açma veya kapatma seçimin hatırlanır. Ücret oluşmaması için faturalandırması kapalı bir Google AI Studio projesinin anahtarını kullan. " +
    "ANITA hesabının faturalandırma durumunu göremez veya değiştiremez. Gizli bilgileri Gemini’ye gönderme.";

 public final class GeminiBridge {
  @JavascriptInterface public void configure(){runOnUiThread(()->openGeminiSettings());}
  @JavascriptInterface public void voiceStudio(){runOnUiThread(()->openVoiceStudio());}
  @JavascriptInterface public void send(String text,boolean spoken){runOnUiThread(()->sendGemini(text,spoken));}
  @JavascriptInterface public void karargah(){runOnUiThread(()->{if(!closed&&foreground)KarargahActivity.open(Lab.this);});}
  @JavascriptInterface public boolean karargahCommand(String text){if(!KarargahCommand.open(text))return false;karargah();return true;}
  @JavascriptInterface public boolean updateReview(String text,boolean spoken){
   UpdateReviewSpec.Scope scope=UpdateReviewSpec.parse(text);if(scope==null)return false;
   runOnUiThread(()->{if(!closed&&foreground)requestUpdateReview(scope,spoken,null);});return true;
  }
  @JavascriptInterface public boolean reminder(String text,boolean spoken){
   if(ReminderCommand.parse(text,java.time.LocalDateTime.now())==null)return false;
   runOnUiThread(()->{if(!closed&&foreground)handleReminder(text,spoken,false);});return true;
  }
  @JavascriptInterface public boolean navigation(String text){
   if(NavigationCommand.parse(text)==null)return false;
   runOnUiThread(()->{if(!closed&&foreground&&!TabletActions.openNavigation(Lab.this,text))floatNotice("Google Haritalar açılamadı. Uygulamanın yüklü ve etkin olduğundan emin ol.");});return true;
  }
  @JavascriptInterface public void screenSettings(){runOnUiThread(()->openScreenSettings());}
  @JavascriptInterface public void apps(){runOnUiThread(()->openAppCatalog());}
  @JavascriptInterface public void floating(){runOnUiThread(()->floatPressed());}
  @JavascriptInterface public void voice(){runOnUiThread(()->voicePressed());}
  @JavascriptInterface public void live(){runOnUiThread(()->livePressed());}
  @JavascriptInterface public void status(){runOnUiThread(()->showGeminiStatus());}
  @JavascriptInterface public void setTheme(String theme){runOnUiThread(()->{
   if(closed||!foreground||!("classic".equals(theme)||"redwhite".equals(theme)))return;
   getSharedPreferences("anita_appearance",MODE_PRIVATE).edit().putString("theme",theme).apply();
  });}
  @JavascriptInterface public void setAvatarPalette(String palette){runOnUiThread(()->{
   if(closed||!foreground||!("white".equals(palette)||"red".equals(palette)||"human".equals(palette)||"ruby".equals(palette)))return;
   getSharedPreferences("anita_appearance",MODE_PRIVATE).edit().putString("avatarPalette",palette).apply();
   AnitaFloat.updateAvatarPalette();showControlStatus();
  });}
  @JavascriptInterface public void setSearchCard(boolean on){runOnUiThread(()->{
   if(closed||!foreground)return;
   getSharedPreferences("anita_appearance",MODE_PRIVATE).edit().putBoolean("searchCard",on).apply();
   showControlStatus();
  });}
  @JavascriptInterface public void setPen(boolean on){runOnUiThread(()->{
   if(closed||!foreground)return;
   getSharedPreferences("anita_appearance",MODE_PRIVATE).edit().putBoolean("pen",on).apply();
   AnitaFloat.updatePen();showControlStatus();
  });}
  @JavascriptInterface public void setPersona(boolean on){runOnUiThread(()->{
   if(closed||!foreground)return;
   getSharedPreferences("anita_appearance",MODE_PRIVATE).edit().putBoolean("persona",on).apply();
   showControlStatus();
  });}
  @JavascriptInterface public void setShareNotes(boolean on){runOnUiThread(()->{
   if(closed||!foreground)return;
   getSharedPreferences("anita_memory",MODE_PRIVATE).edit().putBoolean("share",on).apply();
   showControlStatus();
  });}
  @JavascriptInterface public void controlStatus(){runOnUiThread(()->showControlStatus());}

 }
 private boolean floatSystem,floatWake,floatLive,floatResearch,floatFallback,floatProbe;
 private String floatLiveModel=GeminiLive.MODEL;
 private long liveDeadline;
 private android.widget.Spinner liveModelPicker(){
  android.widget.Spinner picker=new android.widget.Spinner(this);
  android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<>(this,android.R.layout.simple_spinner_item,GeminiLive.MODEL_LABELS);
  adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);picker.setAdapter(adapter);
  String saved=GeminiLive.savedModel(geminiConfig.getString("selected_live_model",null));
  for(int i=0;i<GeminiLive.MODEL_IDS.length;i++)if(GeminiLive.MODEL_IDS[i].equals(saved))picker.setSelection(i);
  return picker;
 }
 private String selectedLive(android.widget.Spinner picker){return GeminiLive.MODEL_IDS[Math.max(0,picker.getSelectedItemPosition())];}
 private android.widget.CheckBox liveFallbackOption(){android.widget.CheckBox option=new android.widget.CheckBox(this);option.setText("4 Live bağlantısı kesilirse 3.8 Live’a bir kez geç (yeni oturum)");option.setChecked(false);return option;}
 private boolean saveLiveChoice(android.widget.Spinner picker,android.widget.CheckBox fallback){String model=selectedLive(picker);geminiConfig.edit().putString("selected_live_model",model).apply();return fallback.isChecked()&&GeminiLive.MODEL.equals(model);}
 static String selectedLiveVoice(android.content.Context c){
  return LiveVoices.name(c.getSharedPreferences("gemini_settings",MODE_PRIVATE).getString(LiveVoices.PREF,""));
 }
 private void cancelVoicePreview(){
  VoicePreview previous=voicePreview;
  voicePreview=null;
  if(previous!=null)previous.close();
 }
 private void openVoiceStudio(){
  if(closed||!foreground||geminiDialog!=null||live!=null||geminiBusy||systemRecognition||voice.isListening()||voice.isSpeaking()){floatNotice("Ses seçimi için mevcut sohbeti durdur.");return;}
  android.widget.LinearLayout content=new android.widget.LinearLayout(this);
  content.setOrientation(android.widget.LinearLayout.VERTICAL);
  int pad=(int)(20*getResources().getDisplayMetrics().density);
  content.setPadding(pad,pad,pad,pad);
  android.widget.TextView label=new android.widget.TextView(this);
  label.setText("NATIVE LIVE  •  "+GeminiLive.modelLabel(GeminiLive.savedModel(geminiConfig.getString("selected_live_model",null)))+"\nKadın ve erkek sesleri arasından seçim yap.");
  label.setTextSize(14);
  content.addView(label);
  android.widget.Spinner picker=new android.widget.Spinner(this);
  android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<>(this,android.R.layout.simple_spinner_item,LiveVoices.labels());
  adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
  picker.setAdapter(adapter);picker.setSelection(LiveVoices.index(selectedLiveVoice(this)));
  content.addView(picker);
  android.widget.Button listen=new android.widget.Button(this);
  listen.setText("SESİ DİNLE");content.addView(listen);
  android.widget.TextView status=new android.widget.TextView(this);
  status.setText("Dinle düğmesi yalnızca kısa bir Türkçe örneği Google’a yollar. Mikrofon açılmaz; mevcut Gemini kotası kullanılır. Kaydedilen ses yeni Live oturumunda geçerli olur.");
  status.setTextSize(13);content.addView(status);
  android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle("ANITA · Voice Studio")
   .setView(content).setNegativeButton("Vazgeç",null).setPositiveButton("Sesi kaydet",(d,w)->{
    geminiConfig.edit().putString(LiveVoices.PREF,LiveVoices.NAMES[Math.max(0,picker.getSelectedItemPosition())]).apply();
    floatNotice("Ses kaydedildi. Yeni Live oturumunda kullanılacak.");
   }).create();
  listen.setOnClickListener(v->{
   if(voicePreview!=null){cancelVoicePreview();listen.setText("SESİ DİNLE");status.setText("Ses denemesi durduruldu.");return;}
   if(AnitaFloat.active!=null||live!=null){status.setText("Önce yüzen ANITA’yı ve açık Live oturumunu kapat.");return;}
   if(!geminiOn||!geminiKeys.hasKey()){status.setText("Ses örneği için önce Gemini’yi etkinleştir ve kendi anahtarını kaydet.");return;}
   try{
    String key=geminiKeys.read();
    if(key==null){status.setText("Gemini anahtarı bulunamadı.");return;}
    final VoicePreview[] attempt=new VoicePreview[1];
    attempt[0]=new VoicePreview(geminiConfig.getString("selected_live_model",null),LiveVoices.NAMES[Math.max(0,picker.getSelectedItemPosition())],new VoicePreview.Listener(){
     @Override public void status(String text){if(voicePreview==attempt[0]&&dialog.isShowing())status.setText(text);}
     @Override public void ended(String text){if(voicePreview!=attempt[0])return;voicePreview=null;if(dialog.isShowing()){status.setText(text);listen.setText("SESİ DİNLE");}}
    });
    voicePreview=attempt[0];listen.setText("DURDUR");voicePreview.start(key);
   }catch(Exception e){cancelVoicePreview();listen.setText("SESİ DİNLE");status.setText("Ses denemesi başlatılamadı.");}
  });
  picker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
   @Override public void onNothingSelected(android.widget.AdapterView<?> parent){}
   @Override public void onItemSelected(android.widget.AdapterView<?> parent,android.view.View view,int position,long id){
    if(voicePreview!=null){cancelVoicePreview();listen.setText("SESİ DİNLE");status.setText("Yeni ses seçildi. Dinle’ye dokun.");}
   }
  });
  showGeminiDialog(dialog);
  dialog.setOnDismissListener(d->{cancelVoicePreview();if(geminiDialog==dialog)geminiDialog=null;showControlStatus();});
 }
 private void setGemini(boolean on){geminiOn=on;geminiConfig.edit().putBoolean("gemini_on",on).apply();}
 private void floatNotice(String message){android.widget.Toast.makeText(this,message,android.widget.Toast.LENGTH_LONG).show();}
 private void stopFloat(){stopService(new Intent(this,AnitaFloat.class));}
 private void openScreenSettings(){
  if(!foreground||closed||geminiDialog!=null)return;
  String status=AnitaScreen.active!=null?"İzin açık. ":"İzin kapalı. ";
  showGeminiDialog(new android.app.AlertDialog.Builder(this).setTitle("Ekran komutları")
   .setMessage(status+"ANITA Ekran Komutları: ekran görüntüsü al/paylaş, ana ekrana dön, geri git, son uygulamalar, bildirim paneli, hızlı ayarlar ve ekranı kilitle. “Ekrana bak” dediğinde o anki tek görüntü kaydedilmeden Google Gemini’ye gönderilir (Gemini açık olmalı). Dokunma ve kaydırma yapılmaz. Ekranı kilitlediğinde yüzen ANITA kapanır. Parlaklık için ayrı Android izni gerekir.")
   .setPositiveButton("Erişilebilirlik ayarları",(d,w)->{
    try{startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS));}
    catch(android.content.ActivityNotFoundException|SecurityException e){floatNotice("Ayarlar’da Erişilebilirlik menüsünü açabilirsin.");}
   }).setNeutralButton("Parlaklık izni",(d,w)->{TabletSystem.Result result=TabletSystem.permission(this);floatNotice(result.text);}).setNegativeButton("Kapat",null).create());
 }
 private void openAppCatalog(){
  if(!foreground||closed||geminiDialog!=null)return;
  java.util.List<TabletActions.App> all=TabletActions.installed(this);
  android.widget.LinearLayout box=new android.widget.LinearLayout(this);
  box.setOrientation(android.widget.LinearLayout.VERTICAL);
  float density=getResources().getDisplayMetrics().density;
  int pad=(int)(18*density);
  box.setPadding(pad,0,pad,0);
  android.widget.EditText search=new android.widget.EditText(this);
  search.setHint("Uygulama ara");search.setSingleLine(true);
  search.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
  box.addView(search,new android.widget.LinearLayout.LayoutParams(-1,-2));
  android.widget.ListView list=new android.widget.ListView(this);
  int height=Math.min(Math.round(430*density),getResources().getDisplayMetrics().heightPixels/2);
  box.addView(list,new android.widget.LinearLayout.LayoutParams(-1,height));
  java.util.Map<String,Integer> count=new java.util.HashMap<>();
  for(TabletActions.App app:all){String k=VoiceCommand.key(app.label);count.put(k,count.getOrDefault(k,0)+1);}
  java.util.List<TabletActions.App> visible=new java.util.ArrayList<>();
  android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<>(this,android.R.layout.simple_list_item_1);
  adapter.setNotifyOnChange(false);
  list.setAdapter(adapter);
  java.util.function.Consumer<String> filter=text->{
   String key=VoiceCommand.key(text);visible.clear();adapter.clear();
   for(TabletActions.App app:all){
    String name=VoiceCommand.key(app.label);
    if(!name.contains(key)&&!name.contains(AppNames.canonical(key)))continue;
    visible.add(app);
    adapter.add(count.getOrDefault(name,0)>1?app.label+"  ("+app.pkg+")":app.label);
   }
   adapter.notifyDataSetChanged();
  };
  filter.accept("");
  search.addTextChangedListener(new android.text.TextWatcher(){
   @Override public void beforeTextChanged(CharSequence t,int a,int c,int f){}
   @Override public void onTextChanged(CharSequence t,int a,int b,int c){filter.accept(t.toString());}
   @Override public void afterTextChanged(android.text.Editable e){}
  });
  android.app.AlertDialog d=new android.app.AlertDialog.Builder(this).setTitle("Uygulamalar")
   .setMessage("Listeden dokunarak aç veya Tül’e uygulamanın adını söyle.")
   .setView(box).setNegativeButton("Kapat",null).create();
  d.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
  list.setOnItemClickListener((parent,row,pos,id)->{
   if(pos>=visible.size())return;
   TabletActions.Result result=TabletActions.open(this,visible.get(pos));
   if(result.success)d.dismiss();else floatNotice(result.message);
  });
  showGeminiDialog(d);
 }
 private void floatPressed(){
  if(!foreground||closed||geminiDialog!=null)return;
  if(AnitaFloat.active!=null){
   stopFloat();floatNotice("Yüzen ANITA kapatıldı.");return;
  }
  if(live!=null||geminiBusy||voice.isListening()||systemRecognition){floatNotice("Önce açık konuşma turunu bitir.");return;}
  if(!android.provider.Settings.canDrawOverlays(this)){
   showGeminiDialog(new android.app.AlertDialog.Builder(this).setTitle("Yüzen ANITA")
    .setMessage("Tül avatarını ana ekranda ve diğer uygulamaların üzerinde göstermek için Android ayarından ANITA’ya izin ver. Sonra buraya dönüp Yüzen ANITA’ya tekrar dokun.")
    .setNegativeButton("Vazgeç",null).setPositiveButton("Android ayarları",(d,w)->{
     try{startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}
     catch(android.content.ActivityNotFoundException|SecurityException e){floatNotice("Android ayarlarından diğer uygulamaların üzerinde gösterme iznini açabilirsin.");}
    }).create());
   return;
  }
  android.widget.CheckBox system=new android.widget.CheckBox(this);
  system.setText("Gerekirse Android sistem tanımasını kullan");
  android.widget.CheckBox wake=new android.widget.CheckBox(this);
  wake.setText("Anita deyince dinle (cihaz içi; Live açıksa başlat / devam et)");wake.setChecked(true);
  android.widget.CheckBox liveOpt=new android.widget.CheckBox(this);
  liveOpt.setText("Yüzen Gemini Live (ses Google’a gönderilir; en çok 30 dakika)");
  android.widget.CheckBox probe=new android.widget.CheckBox(this);probe.setText("Yerel hızlı komut deneyi (ölçüm; işlem yapmaz)");probe.setChecked(false);
  android.widget.CheckBox researchOpt=new android.widget.CheckBox(this);
  researchOpt.setText("Live internet araştırması (Google; yalnızca faturalandırması kapalı anahtar)");
  android.widget.Spinner picker=liveModelPicker();android.widget.CheckBox fallback=liveFallbackOption();
  liveOpt.setChecked(geminiOn);liveOpt.setEnabled(geminiOn);researchOpt.setEnabled(geminiOn);picker.setEnabled(geminiOn);fallback.setEnabled(geminiOn);probe.setEnabled(geminiOn);
  if(!geminiOn)liveOpt.setText("Yüzen Gemini Live (Gemini kapalı; önce Gemini ayarlarından aç)");
  liveOpt.setOnCheckedChangeListener((button,checked)->{researchOpt.setEnabled(checked);picker.setEnabled(checked);fallback.setEnabled(checked);probe.setEnabled(checked);if(!checked){researchOpt.setChecked(false);fallback.setChecked(false);probe.setChecked(false);}});
  android.widget.LinearLayout opt=new android.widget.LinearLayout(this);opt.setOrientation(android.widget.LinearLayout.VERTICAL);
  int pad=(int)(20*getResources().getDisplayMetrics().density);
  opt.setPadding(pad,0,pad,0);opt.addView(system);opt.addView(wake);opt.addView(liveOpt);opt.addView(picker);opt.addView(fallback);opt.addView(researchOpt);opt.addView(probe);
  showGeminiDialog(new android.app.AlertDialog.Builder(this).setTitle("Yüzen ANITA’yı aç")
   .setMessage("Yüzen Gemini Live açıkken avatara dokun veya “Anita” de: canlı sohbet başlar ve ses Google’a gider. “Dur” de veya tekrar dokun: canlı mikrofon kapanır. “Anita” de veya dokun: mümkünse sohbet kaldığı yerden devam eder. 60 saniye sessizlikte kendiliğinden duraklar. En çok 30 dakika; bağlantı bağlamı geri alınamazsa yeni sohbet açılır. Uzun basış yüzen ANITA’yı tamamen kapatır. İsteğe bağlı Anita uyandırması yalnızca cihazda çalışır; duraklatıldığında açık kalabilir. Live kapalıyken yerel tablet komutları çalışır, normal bulut sohbeti yapılmaz. Sistem tanıması komut sesini internete gönderebilir. Live açıkken komutların sesi de Google’a gider; komutlar cihazda uygulanır. YouTube arama metni YouTube’a gider. Faturalandırması kapalı kendi anahtarını kullan; Uzun sohbet kotanı daha fazla kullanabilir. İnternet araştırması seçilirse Google Search kullanılır; arama kotası ayrı olabilir. ANITA kotayı ve faturayı göremez.")
   .setView(opt)
   .setNegativeButton("Vazgeç",null).setPositiveButton("Aç",(d,w)->{
    floatSystem=system.isChecked();floatWake=wake.isChecked();floatLive=liveOpt.isChecked();floatResearch=floatLive&&researchOpt.isChecked();floatLiveModel=selectedLive(picker);floatFallback=floatLive&&saveLiveChoice(picker,fallback);floatProbe=floatLive&&probe.isChecked();
    if(checkSelfPermission(MIC)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{MIC},FLOAT_MIC);
    else startFloat();
   }).create());
 }
 private void startFloat(){
  if(isFinishing()||closed||!foreground||!android.provider.Settings.canDrawOverlays(this))return;
  voice.stopSpeech();
  try{startForegroundService(AnitaFloat.enable(this,geminiModel,floatSystem,geminiOn,floatWake,floatLive,floatResearch,floatLiveModel,floatFallback,floatProbe));}
  catch(RuntimeException e){floatNotice("Yüzen ANITA başlatılamadı. İzinleri kontrol edip tekrar dene.");}
 }
 private String jsText(String value){
  return org.json.JSONObject.quote(value).replace("\u2028","\\u2028").replace("\u2029","\\u2029");
 }
 private void voiceEvent(String type,String value){
  if(!closed&&page!=null)page.evaluateJavascript("window.anitaVoiceEvent&&window.anitaVoiceEvent("+jsText(type)+","+jsText(value)+")",null);
 }
 private void livePressed(){
  if(live!=null){live.close();return;}
  if(closed||!foreground||geminiBusy||geminiDialog!=null||systemRecognition||voice.isListening()||voice.isSpeaking())return;
  if(!geminiKeys.hasKey()){floatNotice("Önce Gemini ayarlarından kendi API anahtarını kaydet.");return;}
  if(!geminiOn){floatNotice("Gemini kapalı. Önce Gemini ayarlarından etkinleştir.");return;}
  if(checkSelfPermission(MIC)!=PackageManager.PERMISSION_GRANTED){
   floatNotice("Gemini Live için Android mikrofon iznini aç; sonra yeniden başlat.");
   requestPermissions(new String[]{MIC},15);return;
  }
  android.widget.CheckBox researchOpt=new android.widget.CheckBox(this);
  researchOpt.setText("Live internet araştırması (Google; yalnızca faturalandırması kapalı anahtar)");
  android.widget.Spinner picker=liveModelPicker();android.widget.CheckBox fallback=liveFallbackOption();
  android.widget.LinearLayout options=new android.widget.LinearLayout(this);options.setOrientation(android.widget.LinearLayout.VERTICAL);int pad=(int)(20*getResources().getDisplayMetrics().density);options.setPadding(pad,0,pad,0);options.addView(picker);options.addView(fallback);options.addView(researchOpt);
  showGeminiDialog(new android.app.AlertDialog.Builder(this).setTitle("Gemini Live · Ayrı sohbet modu")
   .setMessage("Konuşmayı başlattığında mikrofon sesi Google Gemini Live’a gönderilir. Ana ekranda tablet komutları ve uyandırma bu oturumdan ayrıdır. 60 saniye sessizlikte kendiliğinden kapanır. En çok 30 dakika; durdurduğunda veya uygulamadan ayrıldığında bağlantı kapanır. Fatura oluşmaması için faturalandırması kapalı kendi Google AI Studio anahtarını kullan. Uzun sohbet kotanı daha fazla kullanabilir. İnternet araştırması seçilirse Google Search kullanılır; arama kotası ayrı olabilir. ANITA faturalandırma durumunu göremez; İsteğe bağlı yedek geçiş yalnızca seçili 4 Live’dan 3.8 Live’a, tek sefer yeni oturum açar; önceki sohbet korunmaz. Ücretli plana geçiş yoktur.")
   .setView(options).setNegativeButton("Vazgeç",null).setPositiveButton("Sesli sohbeti başlat",(d,w)->{boolean allow=saveLiveChoice(picker,fallback);liveDeadline=android.os.SystemClock.elapsedRealtime()+30*60*1000;startLive(researchOpt.isChecked(),selectedLive(picker),allow);}).create());
 }
 private void startLive(boolean research,String model,boolean fallback){
  if(closed||!foreground||!geminiOn||live!=null)return;
  try{
   String key=geminiKeys.read();
   if(key==null){floatNotice("Gemini anahtarı bulunamadı.");return;}
   live=new GeminiLive(new GeminiLive.Listener(){
    @Override public void state(String phase,String detail){if(!closed&&live!=null){liveEvent(true,phase,detail);}}
    @Override public void polite(){if(closed)return;personaOff(Lab.this);showControlStatus();}
    @Override public void userTurn(String text){
     if(closed||!foreground||live==null)return;
     if(KarargahCommand.open(text)){live.localCommandFeedback();KarargahActivity.open(Lab.this);return;}
     UpdateReviewSpec.Scope scope=UpdateReviewSpec.parse(text);
     if(scope!=null){live.localCommandFeedback();requestUpdateReview(scope,true,live);return;}
     if(ReminderCommand.parse(text,java.time.LocalDateTime.now())!=null){handleReminder(text,true,true);return;}
     if(NavigationCommand.parse(text)!=null){live.localCommandFeedback();if(!TabletActions.openNavigation(Lab.this,text))floatNotice("Google Haritalar açılamadı. Uygulamanın yüklü ve etkin olduğundan emin ol.");}
    }
    @Override public void promptText(String text){if(closed||!foreground||live==null)return;showPromptDialog(text);}
    @Override public void researchSources(String detail){if(!closed&&live!=null)floatNotice(detail);}
    @Override public void ended(String message){ended(message,false);}
    @Override public void ended(String message,boolean retryable){live=null;if(closed)return;
     if(retryable&&fallback&&foreground&&GeminiLive.MODEL.equals(model)&&android.os.SystemClock.elapsedRealtime()+20000<liveDeadline){floatNotice("4 Live bağlantısı kesildi. 3.8 Live ile yeni oturum açılıyor.");startLive(research,GeminiLive.FALLBACK,false);return;}
     liveEvent(false,"idle",message);
    }
   },false,research,model,liveDeadline-android.os.SystemClock.elapsedRealtime());
   liveEvent(true,"starting",GeminiLive.modelLabel(model)+" bağlanıyor…");live.notes(notesForGemini(this));live.persona(personaForGemini(this));live.voice(selectedLiveVoice(this));live.start(key);
  }catch(Exception ex){if(live!=null)live.close();else floatNotice("Gemini Live başlatılamadı.");}
 }
 private void liveEvent(boolean active,String phase,String detail){
  if(closed||page==null)return;
  page.evaluateJavascript("window.anitaLiveEvent&&window.anitaLiveEvent("+active+","+org.json.JSONObject.quote(phase)+","+org.json.JSONObject.quote(detail)+")",null);
 }
 private void voicePressed(){
  if(closed||!foreground||live!=null||!geminiOn||geminiBusy||systemRecognition||voicePermissionPending||geminiDialog!=null)return;
  if(voice.isSpeaking()){voice.stopSpeech();return;}
  if(voice.isListening()){voice.cancelListening();return;}
  if(!voiceNoticeSeen){
   showGeminiDialog(new android.app.AlertDialog.Builder(this).setTitle("Türkçe sesli sohbet")
    .setMessage("Konuş’a dokunduğunda ANITA bir cümle dinler. Tanınan metin seçtiğin Gemini modeline gönderilir. Yanıt Android’in cihazdaki Türkçe sesiyle okunur. Arka planda dinleme yapılmaz.")
    .setNegativeButton("Vazgeç",null)
    .setPositiveButton("Konuş",(d,w)->{voiceNoticeSeen=true;startVoice();}).create());
   return;
  }
  startVoice();
 }
 private void startVoice(){
  if(closed||!foreground||live!=null||!geminiOn||geminiBusy||systemRecognition)return;
  if(!voice.canListenOnDevice()){offerSystemVoice();return;}
  if(checkSelfPermission(MIC)!=PackageManager.PERMISSION_GRANTED){
   voicePermissionPending=true;requestPermissions(new String[]{MIC},VOICE_MIC);return;
  }
  voice.listenOnDevice();
 }
 private void offerSystemVoice(){
  if(closed||!foreground||live!=null||!geminiOn||geminiBusy)return;
  showGeminiDialog(new android.app.AlertDialog.Builder(this).setTitle("Sistem konuşma tanıma")
   .setMessage("Cihaz içi Türkçe tanıma kullanılamadı. Android’in konuşma hizmetini seçersen hizmet, sesi işlemek için internete gönderebilir. ANITA, çıkan metni Gemini’ye gönderir.")
   .setNegativeButton("Vazgeç",null).setPositiveButton("Sistemle dene",(d,w)->{
    try{
     systemRecognition=true;
     startActivityForResult(AnitaVoice.recognizerIntent(),VOICE_SYSTEM);
    }catch(android.content.ActivityNotFoundException|SecurityException ex){
     systemRecognition=false;
     voiceEvent("problem","Android konuşma tanıma hizmeti bulunamadı. Yazılı sohbeti kullanabilirsin.");
    }
   }).create());
 }
 private void showControlStatus(){
  if(closed||page==null)return;
  try{
   org.json.JSONObject state=new org.json.JSONObject();
   state.put("theme",getSharedPreferences("anita_appearance",MODE_PRIVATE).getString("theme","classic"));
   state.put("avatarPalette",getSharedPreferences("anita_appearance",MODE_PRIVATE).getString("avatarPalette","white"));
   state.put("floating",AnitaFloat.active!=null);
   state.put("searchCard",getSharedPreferences("anita_appearance",MODE_PRIVATE).getBoolean("searchCard",false));
   state.put("pen",getSharedPreferences("anita_appearance",MODE_PRIVATE).getBoolean("pen",false));
   state.put("persona",getSharedPreferences("anita_appearance",MODE_PRIVATE).getBoolean("persona",false));
   state.put("shareNotes",getSharedPreferences("anita_memory",MODE_PRIVATE).getBoolean("share",false));
   state.put("gemini",geminiOn);
   state.put("key",geminiKeys.hasKey());
   state.put("model",geminiModel.label);
   state.put("liveVoice",LiveVoices.label(selectedLiveVoice(this)));
   state.put("screen",AnitaScreen.active!=null);
   state.put("mic",checkSelfPermission(MIC)==PackageManager.PERMISSION_GRANTED);
   state.put("brightness",android.provider.Settings.System.canWrite(this));
   state.put("device",android.os.Build.MODEL+" • Android");
   page.evaluateJavascript("window.anitaControlStatus&&window.anitaControlStatus("+state.toString()+")",null);
  }catch(org.json.JSONException ignored){}
 }
 private void showGeminiStatus(){
  if(!closed&&page!=null)page.evaluateJavascript("window.anitaGeminiStatus&&window.anitaGeminiStatus("+geminiOn+","+geminiKeys.hasKey()+","+org.json.JSONObject.quote(geminiModel.label)+")",null);
 }
 private void geminiResult(boolean ok,String message){geminiResult(ok,message,false);}
 private void geminiResult(boolean ok,String message,boolean retryable){
  if(!closed&&page!=null){
   String quoted=org.json.JSONObject.quote(message).replace("\u2028","\\u2028").replace("\u2029","\\u2029");
   page.evaluateJavascript("window.anitaGeminiResult&&window.anitaGeminiResult("+ok+","+quoted+","+retryable+")",null);
  }
 }
 private void resetGeminiSession(){
  setGemini(false);stopFloat();
  if(voice!=null){voice.cancelListening();voice.stopSpeech();}
  while(geminiHistory.length()>0)geminiHistory.remove(geminiHistory.length()-1);
 }
 private void showGeminiDialog(android.app.AlertDialog dialog){
  geminiDialog=dialog;
  dialog.setOnDismissListener(d->{if(geminiDialog==dialog)geminiDialog=null;showControlStatus();});
  dialog.show();
 }
 private void openGeminiSettings(){
  if(closed||live!=null||geminiBusy||geminiDialog!=null||voice.isListening()||systemRecognition)return;
  if(!geminiKeys.hasKey()){askGeminiKey();return;}
  String[] items={geminiOn?"Gemini’yi kapat":"Gemini’yi aç","Model seç · "+geminiModel.label,"API anahtarını değiştir","API anahtarını sil"};
  showGeminiDialog(new android.app.AlertDialog.Builder(this).setTitle("Gemini metin sohbeti")
   .setItems(items,(d,which)->{
    if(which==0){
     if(geminiOn){resetGeminiSession();showGeminiStatus();}
     else {d.dismiss();showGeminiDialog(new android.app.AlertDialog.Builder(this).setTitle("Gemini’yi aç")
        .setMessage(GEMINI_CONSENT).setNegativeButton("Vazgeç",null)
        .setPositiveButton("Etkinleştir",(a,b)->{stopFloat();setGemini(true);showGeminiStatus();}).create());}
    }
    if(which==1){d.dismiss();chooseGeminiModel();}
    if(which==2){d.dismiss();askGeminiKey();}
    if(which==3){
     resetGeminiSession();
     if(!geminiKeys.clear())android.widget.Toast.makeText(this,"Anahtar silinemedi.",android.widget.Toast.LENGTH_SHORT).show();
     showGeminiStatus();
    }
   }).setNegativeButton("Kapat",null).create());
 }
 private void chooseGeminiModel(){
  GeminiChat.Model[] models=GeminiChat.Model.values();
  String[] labels=new String[models.length];
  for(int i=0;i<models.length;i++)labels[i]="Gemini "+models[i].label;
  int[] selection={geminiModel.ordinal()};
  showGeminiDialog(new android.app.AlertDialog.Builder(this)
   .setTitle("Model seç · Model değişirse bağlam sıfırlanır")
   .setSingleChoiceItems(labels,selection[0],(dialog,index)->selection[0]=index)
   .setNegativeButton("Vazgeç",null).setPositiveButton("Seç",(dialog,which)->{
    GeminiChat.Model chosen=models[selection[0]];
    if(chosen==geminiModel)return;
    stopFloat();geminiModel=chosen;
    geminiConfig.edit().putString("selected_model",chosen.id).apply();
    while(geminiHistory.length()>0)geminiHistory.remove(geminiHistory.length()-1);
    showGeminiStatus();
    android.widget.Toast.makeText(this,"Gemini "+chosen.label+" seçildi. Yeni sohbet bağlamı.",android.widget.Toast.LENGTH_SHORT).show();
   }).create());
 }
 private void askGeminiKey(){
  android.widget.EditText field=new android.widget.EditText(this);
  field.setSingleLine(true);
  field.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(512)});
  field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
  field.setHint("Google AI Studio API anahtarı");
  android.widget.FrameLayout box=new android.widget.FrameLayout(this);
  int pad=(int)(24*getResources().getDisplayMetrics().density);
  box.setPadding(pad,0,pad,0); box.addView(field);
  android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setTitle("Gemini API anahtarı")
    .setMessage(GEMINI_CONSENT).setView(box).setNegativeButton("Vazgeç",null)
    .setPositiveButton("Kaydet ve aç",null).create();
  dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  showGeminiDialog(dialog);
  dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
   String key=field.getText().toString().trim();
   if(!key.matches("[A-Za-z0-9._-]{16,512}")){field.setError("API anahtarını kontrol et.");return;}
   try{
    geminiKeys.save(key);
    resetGeminiSession();setGemini(true);
    field.getText().clear();dialog.dismiss();showGeminiStatus();
   }catch(Exception ex){field.setError("Anahtar güvenli olarak kaydedilemedi.");}
  });
 }
 static java.util.List<String> notes(android.content.Context c){
  String saved=c.getSharedPreferences("anita_memory",MODE_PRIVATE).getString("notes","");
  java.util.List<String> notes=new java.util.ArrayList<>();
  if(!saved.isEmpty())java.util.Collections.addAll(notes,saved.split("\n"));
  return notes;
 }
 /** Notes stay in this app's private preferences; Android backup is off in the manifest. */
 static String remember(android.content.Context c,Memory memory){
  java.util.List<String> notes=notes(c);
  String reply=memory.apply(notes,android.os.SystemClock.elapsedRealtime());
  c.getSharedPreferences("anita_memory",MODE_PRIVATE).edit().putString("notes",String.join("\n",notes)).apply();
  return reply;
 }
 /** Empty unless the user switched sharing on. */
 static String notesForGemini(android.content.Context c){
  return c.getSharedPreferences("anita_memory",MODE_PRIVATE).getBoolean("share",false)?Memory.promptBlock(notes(c)):"";
 }
 /** Empty unless the user switched the persona on. */
 static String personaForGemini(android.content.Context c){
  return c.getSharedPreferences("anita_appearance",MODE_PRIVATE).getBoolean("persona",false)?Persona.text(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)):"";
 }
 static void personaOff(android.content.Context c){c.getSharedPreferences("anita_appearance",MODE_PRIVATE).edit().putBoolean("persona",false).apply();}
 private void requestUpdateReview(UpdateReviewSpec.Scope scope,boolean spoken,GeminiLive session){
  if(reviewBusy||geminiBusy){floatNotice("Başka bir Gemini isteği sürüyor.");return;}
  if(!geminiOn){floatNotice("Güncelleme modu için Gemini’yi ayarlardan aç.");return;}
  reviewBusy=true;final GeminiChat.Model model=geminiModel;final int turn=session==null?0:session.speechCount();
  floatNotice("Güncelleme modu · Public GitHub kaynakları okunuyor. Seçili Gemini kotası kullanılır.");
  geminiWorker.execute(()->{
   UpdateReview.Report report=null;String failure=null;
   try{report=UpdateReview.run(scope,model,geminiKeys.read());}
   catch(UpdateReview.ReviewException|GeminiChat.ChatException ex){failure=ex.getMessage();}
   catch(Exception ex){failure="Kod incelemesi tamamlanamadı. Bağlantıyı ve Gemini anahtarını kontrol et.";}
   final UpdateReview.Report result=report;final String error=failure;
   runOnUiThread(()->{
    reviewBusy=false;if(closed||!foreground||!geminiOn)return;
    if(error!=null){floatNotice(error);return;}
    showTextCard("pen","Güncelleme Modu",result.card);
    if(spoken&&(session==null&&live==null||session!=null&&session==live&&session.factCurrent(turn))){
     if(session!=null){voice.stopSpeech();reminderSpeechSession=session;session.pauseForLocalScreenshot(true);}
     voice.speak(result.speech);
    }
   });
  });
 }
 private void finishReminderSpeech(){
  GeminiLive session=reminderSpeechSession;reminderSpeechSession=null;
  if(session!=null&&session==live)session.pauseForLocalScreenshot(false);
 }
 private boolean handleReminder(String raw,boolean spoken,boolean fromLive){
  ReminderCommand cmd=ReminderCommand.parse(raw,java.time.LocalDateTime.now());if(cmd==null)return false;
  if(fromLive&&live!=null)live.localCommandFeedback();
  ReminderAccess.Reply result=ReminderAccess.run(this,cmd);
  if(fromLive)floatNotice(result.secret?"Hatırlatıcılar okunuyor.":result.text);
  else geminiResult(result.success,result.secret?"Hatırlatıcı listesi ayrı pencerede.":result.text);
  if(result.setup){ReminderAccess.showSetup(this);return true;}
  if(result.secret&&!fromLive)new android.app.AlertDialog.Builder(this).setTitle("Hatırlatıcılar").setMessage(result.text).setPositiveButton("Kapat",null).show();
  if(spoken&&foreground){
   if(fromLive&&live!=null){voice.stopSpeech();reminderSpeechSession=live;live.pauseForLocalScreenshot(true);}
   voice.speak(result.text);
  }
  return true;
 }
 private void sendGemini(String raw,boolean spoken){
  if(closed)return;
  if(KarargahCommand.open(raw)&&foreground){if(live!=null)live.localCommandFeedback();KarargahActivity.open(this);return;}
  UpdateReviewSpec.Scope scope=UpdateReviewSpec.parse(raw);
  if(scope!=null&&foreground){if(live!=null)live.localCommandFeedback();requestUpdateReview(scope,spoken,live);return;}
  if(foreground&&handleReminder(raw,spoken,live!=null))return;
  NavigationCommand navigation=NavigationCommand.parse(raw);
  if(navigation!=null&&foreground){
   if(live!=null)live.localCommandFeedback();
   if(TabletActions.openNavigation(this,raw))geminiResult(true,"Google Haritalar açılıyor.");
   else geminiResult(false,"Google Haritalar açılamadı. Uygulamanın yüklü ve etkin olduğundan emin ol.");
   return;
  }
  if(live!=null){geminiResult(false,"Önce Gemini Live sohbetini kapat.");return;}
  if(!geminiOn){geminiResult(false,"Gemini kapalı. Ayarlardan etkinleştir.");return;}
  if(geminiBusy){geminiResult(false,"Önceki Gemini yanıtı bekleniyor.");return;}
  String text=raw==null?"":raw.trim();
  if(text.isEmpty()||text.length()>400){geminiResult(false,"Bir iletide en fazla 400 karakter gönderebilirsin.");return;}
  if(Persona.polite(text)&&!personaForGemini(this).isEmpty()){
   personaOff(this);showControlStatus();String reply="Tamam, kibar moda döndüm.";geminiResult(true,reply);if(spoken&&foreground)voice.speak(reply);return;
  }
  Memory memory=Memory.parse(text);
  if(memory!=null){String reply=remember(this,memory);geminiResult(true,reply);if(spoken&&foreground)voice.speak(reply);return;}
  String reaction=LocalReaction.reply(text);
  if(reaction!=null){geminiResult(true,reaction);if(spoken&&foreground)voice.speak(reaction);return;}
  CalendarCommand calendar=CalendarCommand.parse(text,java.time.LocalDateTime.now());
  if(calendar!=null){
   CalendarAccess.Reply reply=CalendarAccess.run(this,calendar);
   if(calendar.kind==CalendarCommand.Kind.READ&&!CalendarAccess.allowed(this))requestPermissions(new String[]{CalendarAccess.PERMISSION},CALENDAR);
   // Event titles stay out of the page: a native dialog shows them.
   geminiResult(true,reply.secret?"Takvim yanıtı ayrı pencerede.":reply.text);
   if(reply.secret)new android.app.AlertDialog.Builder(this).setTitle("Takvim").setMessage(reply.text).setPositiveButton("Kapat",null).show();
   if(spoken&&foreground)voice.speak(reply.text);
   return;
  }
  SystemCommand command=SystemCommand.parse(text);
  if(command!=null){
   TabletSystem.Result result=TabletSystem.run(this,command);
   geminiResult(result.success,result.text==null?"Komut tamamlandı.":result.text);
   if(spoken&&foreground&&result.speak&&result.text!=null)voice.speak(result.text);
   return;
  }
  VoiceCommand app=VoiceCommand.parse(text);
  if(app!=null){
   TabletActions.Result result=TabletActions.run(this,app);
   if(result!=null){
    geminiResult(result.success,result.message==null?"Komut tamamlandı.":result.message);
    if(!result.success&&spoken&&foreground)voice.speak("Uygulamayı açamadım.");
    return;
   }
  }
  ScreenCommand screen=ScreenCommand.parse(text);
  if(screen!=null||SystemCommand.looksLikeLocal(text)){
   geminiResult(false,screen!=null?"Ekran görüntüsü için yüzen ANITA üzerinden komut ver.":"Komutu tam anlayamadım. Örneğin ekran parlaklığını yüzde yirmi yap diyebilirsin.");
   return;
  }
  String history=geminiHistory.toString();
  GeminiChat.Model requestModel=geminiModel;
  String shared=notesForGemini(this),persona=personaForGemini(this);
  geminiBusy=true;
  geminiWorker.execute(()->{
   GeminiChat.Reply answer=null;
   String error=null;
   boolean retryable=false;
   try{
    String key=geminiKeys.read();
    if(key==null)throw new GeminiChat.ChatException("API anahtarını Gemini ayarlarında yeniden kaydet.");
    answer=GeminiChat.send(requestModel,key,new org.json.JSONArray(history),text,shared,persona);
   }catch(GeminiChat.ChatException ex){error=ex.getMessage();retryable=ex.retryable;}
   catch(java.io.IOException ex){error="Gemini bağlantısı kurulamadı. İnterneti kontrol et.";retryable=true;}
   catch(Exception ex){error="Gemini yanıtı işlenemedi. Anahtarı veya bağlantıyı kontrol et.";}
   final GeminiChat.Reply result=answer;
   final String failure=error;
   final boolean offerRetry=retryable;
   runOnUiThread(()->{
    if(closed)return;
    geminiBusy=false;
    if(failure!=null){geminiResult(false,failure,offerRetry);return;}
    try{
     geminiHistory.put(GeminiChat.turn("user",text));geminiHistory.put(result.modelTurn);
     while(geminiHistory.length()>GeminiChat.HISTORY){geminiHistory.remove(0);geminiHistory.remove(0);}
    }catch(org.json.JSONException ex){resetGeminiSession();showGeminiStatus();}
    geminiResult(true,result.text);
    if(spoken&&foreground&&geminiOn)voice.speak(result.text);
   });
  });
 }

 @Override public void onCreate(Bundle b){
  super.onCreate(b);
  voice=new AnitaVoice(this,new AnitaVoice.Listener(){
   @Override public void state(String state){if("idle".equals(state))finishReminderSpeech();voiceEvent("state",state);}
   @Override public void transcript(String text){if(geminiOn&&!geminiBusy)voiceEvent("transcript",text);}
   @Override public void problem(String message){finishReminderSpeech();voiceEvent("problem",message);}
   @Override public void systemFallback(){offerSystemVoice();}
  });
  geminiKeys=new GeminiKeyStore(this);
  geminiConfig=getSharedPreferences("gemini_settings",MODE_PRIVATE);
  geminiModel=GeminiChat.Model.saved(geminiConfig.getString("selected_model",null));
  geminiOn=geminiConfig.getBoolean("gemini_on",false)&&geminiKeys.hasKey();
  page=new WebView(this);
  page.setBackgroundColor(0xff050a15);
  android.widget.FrameLayout root=new android.widget.FrameLayout(this);root.addView(page);
  if(android.os.Build.VERSION.SDK_INT>=35){
   getWindow().setDecorFitsSystemWindows(false);
   root.setOnApplyWindowInsetsListener((v,insets)->{
    android.graphics.Insets i=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
    v.setPadding(i.left,i.top,i.right,i.bottom);
    return WindowInsets.CONSUMED;
   });
  }
  WebSettings s=page.getSettings();
  s.setJavaScriptEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);
  s.setBlockNetworkLoads(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  page.addJavascriptInterface(new GeminiBridge(),"AnitaNative");
  page.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
    String url=r.getUrl().toString();
    try{
     if(url.equals(HOME+"index.html"))return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));
     if(url.equals(HOME+"concept.png"))return new WebResourceResponse("image/png",null,getAssets().open("concept.png"));
     if(url.equals(HOME+"tul-human.webp"))return new WebResourceResponse("image/webp",null,getAssets().open("tul-human.webp"));
     if(url.equals(HOME+"tul-overlay.webp"))return new WebResourceResponse("image/webp",null,getAssets().open("tul-overlay.webp"));
    }catch(IOException ignored){}
    return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
   }
  });
  page.setWebChromeClient(new WebChromeClient(){
   @Override public void onPermissionRequest(PermissionRequest r){
    if(!HOME.equals(r.getOrigin().toString())||requesting||!Arrays.asList(r.getResources()).contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)){r.deny();return;}
    if(checkSelfPermission(MIC)==PackageManager.PERMISSION_GRANTED)r.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
    else{mic=r;requesting=true;requestPermissions(new String[]{MIC},10);}
   }
   @Override public void onPermissionRequestCanceled(PermissionRequest r){if(r==mic)mic=null;}
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
    if(files!=null)files.onReceiveValue(null);
    files=cb;
    Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE);
    pick.setType(Arrays.asList(p.getAcceptTypes()).contains("audio/*")?"audio/*":"*/*");
    try{startActivityForResult(pick,11);}catch(android.content.ActivityNotFoundException e){files=null;cb.onReceiveValue(null);}
    return true;
   }
  });
  setContentView(root);page.loadUrl(HOME+"index.html");
 }
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);}
 @Override protected void onResume(){
  super.onResume();
  ReminderAccess.restore(this);
  if(getIntent().getBooleanExtra(ReminderAccess.SETUP,false)){getIntent().removeExtra(ReminderAccess.SETUP);ReminderAccess.showSetup(this);}
  if(getIntent().getBooleanExtra(ASK_CALENDAR,false)){getIntent().removeExtra(ASK_CALENDAR);requestPermissions(new String[]{CalendarAccess.PERMISSION},CALENDAR);}
 }
 @Override public void onRequestPermissionsResult(int code,String[] names,int[] result){
  if(code==ReminderAccess.REQUEST_NOTIFICATION){super.onRequestPermissionsResult(code,names,result);ReminderAccess.restore(this);ReminderAccess.showSetup(this);return;}
  if(code==CALENDAR){super.onRequestPermissionsResult(code,names,result);floatNotice(result.length>0&&result[0]==PackageManager.PERMISSION_GRANTED?"Takvim izni açık. Komutu tekrar söyle.":"Takvim izni verilmedi. Android ayarlarından ANITA’ya takvim izni verebilirsin.");return;}
  if(code==15){super.onRequestPermissionsResult(code,names,result);floatNotice(result.length>0&&result[0]==PackageManager.PERMISSION_GRANTED?"Mikrofon izni açık. Gemini Live’a tekrar dokun.":"Mikrofon izni verilmedi.");return;}
  if(code==FLOAT_MIC){
   super.onRequestPermissionsResult(code,names,result);
   if(result.length>0&&result[0]==PackageManager.PERMISSION_GRANTED)startFloat();
   else floatNotice("Yüzen ANITA için mikrofon izni verilmedi.");
   return;
  }
  if(code==VOICE_MIC){
   voicePermissionPending=false;
   if(result.length>0&&result[0]==PackageManager.PERMISSION_GRANTED)startVoice();
   else voiceEvent("problem","Mikrofon izni verilmedi. Yazılı sohbet açık.");
   return;
  }
  if(code!=10)return;
  requesting=false;PermissionRequest r=mic;mic=null;
  if(r==null)return;
  if(result.length>0&&result[0]==PackageManager.PERMISSION_GRANTED)r.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});else r.deny();
 }
 @Override protected void onActivityResult(int code,int status,Intent data){
  if(code==VOICE_SYSTEM){
   if(!systemRecognition)return;
   systemRecognition=false;
   if(status==RESULT_OK&&data!=null&&geminiOn)
    voice.reportText(data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS));
   return;
  }
  if(code!=11||files==null)return;
  Uri u=status==RESULT_OK&&data!=null?data.getData():null;
  ValueCallback<Uri[]> cb=files;files=null;
  cb.onReceiveValue(u!=null&&"content".equals(u.getScheme())?new Uri[]{u}:null);
 }
 @Override public void onBackPressed(){
  if(live!=null){live.close();return;}
  if(voice.isListening()){voice.cancelListening();return;}
  if(voice.isSpeaking()){voice.stopSpeech();return;}
  page.evaluateJavascript("(function(){if(typeof stop!=='function'||typeof panel==='undefined')return false;if(typeof closeControlCenter==='function'&&closeControlCenter())return true;if(dlg.open)dlg.close();else if(mode)stop();else if(!document.getElementById('resetview').hidden)document.getElementById('resetview').click();else if(panel.classList.contains('focus'))document.getElementById('expand').click();else if(mini)restore();else if(panel.classList.contains('float'))document.getElementById('float').click();else return false;return true})()",value->{if(!"true".equals(value))finish();});
 }
 @Override protected void onStop(){foreground=false;if(voicePreview!=null&&geminiDialog!=null)geminiDialog.dismiss();cancelVoicePreview();if(live!=null)live.close();AnitaFloat.inLab(false);voice.cancelListening();voice.stopSpeech();page.evaluateJavascript("if(typeof mode!=='undefined')stop()",null);page.onPause();super.onStop();}
 @Override protected void onStart(){super.onStart();foreground=true;AnitaFloat.inLab(true);page.onResume();showControlStatus();}
 @Override protected void onDestroy(){
  closed=true;cancelVoicePreview();if(live!=null)live.close();voice.close();geminiWorker.shutdownNow();
  if(geminiDialog!=null)geminiDialog.dismiss();
  page.removeJavascriptInterface("AnitaNative");
  if(mic!=null)mic.deny();if(files!=null)files.onReceiveValue(null);
  if(page.getParent() instanceof ViewGroup)((ViewGroup)page.getParent()).removeView(page);page.destroy();super.onDestroy();
 }
    private void showPromptDialog(String text){showTextCard("prompt","",text);}
    private void showTextCard(String mode,String title,String text){
        android.app.Dialog dialog=new android.app.Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        HoloCard card=PromptCard.view(this,mode,title,text,dialog::dismiss);
        int width=Math.min(PromptCard.dp(this,260),getResources().getDisplayMetrics().widthPixels-PromptCard.dp(this,32)),max=getResources().getDisplayMetrics().heightPixels*3/4;
        dialog.setContentView(card.view,new ViewGroup.LayoutParams(width,max));
        card.height=px->{ViewGroup.LayoutParams lp=card.view.getLayoutParams();lp.height=Math.min(px,max);card.view.setLayoutParams(lp);dialog.getWindow().setLayout(width,lp.height);};
        Window w=dialog.getWindow();w.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0));w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();w.setLayout(width,max);
    }
}
