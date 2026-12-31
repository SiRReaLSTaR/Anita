package com.white.anita;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** All titles and times are persisted locally. No network, no background microphone. */
final class ReminderAccess {
 static final String CHANNEL="anita_reminders", FIRE="com.white.anita.REMINDER_FIRE";
 static final String SETUP="reminderSetup";
 static final int REQUEST_NOTIFICATION=28;
 private static final String PREFS="anita_reminders_v1", ENTRIES="pending";
 private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd MMMM HH:mm",Locale.forLanguageTag("tr-TR"));
 static final class Reply {
  final String text; final boolean success,secret,setup;
  Reply(String text,boolean success,boolean secret,boolean setup){this.text=text;this.success=success;this.secret=secret;this.setup=setup;}
 }
 static void channel(Context c){
  NotificationManager nm=c.getSystemService(NotificationManager.class);
  if(nm==null)return;
  NotificationChannel ch=new NotificationChannel(CHANNEL,"ANITA Hatırlatıcıları",NotificationManager.IMPORTANCE_HIGH);
  ch.setDescription("Senin kurduğun zamanlanmış hatırlatmalar");ch.enableVibration(true);ch.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
  nm.createNotificationChannel(ch);
 }
 static boolean notifications(Context c){
  channel(c);
  NotificationManager n=c.getSystemService(NotificationManager.class);
  if(n==null||!n.areNotificationsEnabled()||(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED))return false;
  NotificationChannel ch=n.getNotificationChannel(CHANNEL);return ch!=null&&ch.getImportance()!=NotificationManager.IMPORTANCE_NONE;
 }
 static boolean exact(Context c){
  AlarmManager a=c.getSystemService(AlarmManager.class);return a!=null&&(Build.VERSION.SDK_INT<31||a.canScheduleExactAlarms());
 }
 private static SharedPreferences prefs(Context c){return c.getSharedPreferences(PREFS,Context.MODE_PRIVATE);}
 private static List<ReminderRecord> records(Context c){
  List<ReminderRecord> out=new ArrayList<>();
  for(String line:prefs(c).getStringSet(ENTRIES,Collections.emptySet())){ReminderRecord r=ReminderRecord.decode(line);if(r!=null)out.add(r);}
  out.sort(Comparator.comparingLong((ReminderRecord r)->r.when).thenComparingInt(r->r.id));return out;
 }
 static synchronized int pendingCount(Context c){return records(c).size();}
 static synchronized List<ReminderRecord> pendingPreview(Context c){List<ReminderRecord> rs=records(c);return new ArrayList<>(rs.subList(0,Math.min(3,rs.size())));}
 private static boolean save(Context c,List<ReminderRecord> rs,int next){
  Set<String> data=new HashSet<>();for(ReminderRecord r:rs)data.add(r.encode());
  SharedPreferences.Editor e=prefs(c).edit().putStringSet(ENTRIES,data);
  if(next>0)e.putInt("next",next);
  return e.commit();
 }
 private static PendingIntent alarm(Context c,int id){
  Intent i=new Intent(c,ReminderReceiver.class).setAction(FIRE).setData(Uri.parse("anita-reminder://alarm/"+id)).putExtra("id",id);
  return PendingIntent.getBroadcast(c,id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 }
 private static boolean schedule(Context c,ReminderRecord r){
  if(!exact(c))return false;
  try{c.getSystemService(AlarmManager.class).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,r.when,alarm(c,r.id));return true;}
  catch(RuntimeException e){return false;}
 }
 private static String date(long when){return DATE.format(Instant.ofEpochMilli(when).atZone(ZoneId.systemDefault()));}
 private static Reply ok(String s){return new Reply(s,true,false,false);}
 private static Reply fail(String s){return new Reply(s,false,false,false);}
 static synchronized Reply run(Context c,ReminderCommand cmd){
  List<ReminderRecord> rs=records(c);
  if(cmd.kind==ReminderCommand.Kind.SETUP)return new Reply("Hatırlatıcı izinlerini kontrol et.",true,false,true);
  if(cmd.kind==ReminderCommand.Kind.UNCLEAR)return fail("Tarihi veya saati anlayamadım. Örneğin: 5 dakika sonra beni uyar ya da yarın saat 10 su içmeyi hatırlat.");
  if(cmd.kind==ReminderCommand.Kind.LIST){
   LocalDate target=LocalDate.now().plusDays(cmd.days==2?1:0);
   StringBuilder b=new StringBuilder();int count=0;
   for(ReminderRecord r:rs){
    LocalDate day=Instant.ofEpochMilli(r.when).atZone(ZoneId.systemDefault()).toLocalDate();
    if(cmd.days!=0&&!target.equals(day))continue;
    if(count++<10)b.append("Numara ").append(r.id).append(", ").append(date(r.when)).append(", ").append(r.title).append(". ");
   }
   String msg=count==0?"Bekleyen hatırlatıcı yok.":count+" hatırlatıcı var. "+b+(count>10?"Diğerlerini Ayarlar bölümünden görebilirsin.":"");
   if(!notifications(c)||!exact(c))msg+=" Bildirim veya alarm izni kapalı; zamanı gelince bildirim garanti değil.";
   return new Reply(msg,true,true,false);
  }
  if(cmd.kind==ReminderCommand.Kind.CANCEL){
   ReminderRecord found=null;for(ReminderRecord r:rs)if(r.id==cmd.id){found=r;break;}
   if(found==null)return fail("Bu numarada bekleyen hatırlatıcı yok.");
   rs.remove(found);if(!save(c,rs,0))return fail("Hatırlatıcı silinemedi.");
   try{c.getSystemService(AlarmManager.class).cancel(alarm(c,found.id));}catch(RuntimeException ignored){}
   return ok(found.id+" numaralı hatırlatıcı iptal edildi.");
  }
  if(!notifications(c)||!exact(c))return new Reply("Hatırlatıcı kurulmadı. Bildirim ve kesin alarm izinlerini açıp komutu tekrar söyle.",false,false,true);
  long when=cmd.at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
  if(when<=System.currentTimeMillis())return fail("Bu saat geçmiş. Gelecek bir saat söyle.");
  for(ReminderRecord r:rs)if(r.same(cmd.title,when)){
   if(schedule(c,r))return ok(r.id+" numaralı hatırlatıcı zaten kurulu: "+date(r.when)+".");
   return fail("Mevcut hatırlatıcı yeniden zamanlanamadı.");
  }
  if(rs.size()>=100)return fail("100 hatırlatıcı sınırına ulaştın. Önce birini iptal et.");
  int id=prefs(c).getInt("next",1);if(id<=0||id==Integer.MAX_VALUE)return fail("Hatırlatıcı numarası oluşturulamadı.");
  ReminderRecord r=new ReminderRecord(id,when,cmd.title);rs.add(r);
  if(!save(c,rs,id+1))return fail("Hatırlatıcı kaydedilemedi.");
  if(!schedule(c,r)){rs.remove(r);save(c,rs,0);return fail("Alarm kurulamadı. İzinleri kontrol edip yeniden dene.");}
  return ok(id+" numaralı hatırlatıcı kuruldu: "+date(when)+".");
 }
 static synchronized void restore(Context c){
  if(!notifications(c)||!exact(c))return;
  for(ReminderRecord r:records(c)){if(r.due(System.currentTimeMillis()))fire(c,r.id);else schedule(c,r);}
 }
 static synchronized void fire(Context c,int id){
  List<ReminderRecord> rs=records(c);ReminderRecord found=null;
  for(ReminderRecord r:rs)if(r.id==id){found=r;break;}
  long now=System.currentTimeMillis();
  if(found==null)return;
  if(!found.due(now)){schedule(c,found);return;}
  if(!notifications(c))return; // keep until permission restored
  try{
   NotificationManager manager=c.getSystemService(NotificationManager.class);
   Intent open=new Intent(c,Lab.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra(SETUP,true);
   PendingIntent tap=PendingIntent.getActivity(c,id,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   Notification publicVersion=new Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.mark).setContentTitle("ANITA hatırlatıcısı").setContentText("Bir hatırlatma zamanı geldi.").build();
   Notification notice=new Notification.Builder(c,CHANNEL).setSmallIcon(R.drawable.mark)
      .setContentTitle(now-found.when>120000?"ANITA · Gecikmiş hatırlatma":"ANITA · Hatırlatma")
      .setContentText(found.title).setStyle(new Notification.BigTextStyle().bigText(found.title))
      .setWhen(found.when).setShowWhen(true).setAutoCancel(true).setCategory(Notification.CATEGORY_REMINDER)
      .setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(publicVersion).setContentIntent(tap).build();
   manager.notify(CHANNEL,found.id,notice);
   rs.remove(found);save(c,rs,0);
  }catch(RuntimeException ignored){}
 }
 static String setupMessage(Context c){
  StringBuilder b=new StringBuilder("Bildirim: "+(notifications(c)?"Açık":"Kapalı")+"\nKesin alarm: "+(exact(c)?"Açık":"Kapalı")+"\n\nİki izin de açıkken tekrar komut ver. Android güç tasarrufu veya zorla durdurma bildirimleri geciktirebilir.\n\nBEKLEYEN HATIRLATICILAR\n");
  List<ReminderRecord> rs=records(c);if(rs.isEmpty())b.append("Henüz hatırlatıcı yok.");
  for(ReminderRecord r:rs)b.append("#").append(r.id).append(" · ").append(date(r.when)).append("\n").append(r.title).append("\n\n");
  return b.toString();
 }
 static void notificationSettings(Activity a){
  if(Build.VERSION.SDK_INT>=33&&a.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
   boolean asked=prefs(a).getBoolean("asked_notifications",false);
   if(!asked||a.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)){prefs(a).edit().putBoolean("asked_notifications",true).apply();a.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},REQUEST_NOTIFICATION);return;}
  }
  try{a.startActivity(new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE,a.getPackageName()).putExtra(Settings.EXTRA_CHANNEL_ID,CHANNEL));}
  catch(RuntimeException e){a.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+a.getPackageName())));}
 }
 static void alarmSettings(Activity a){
  if(Build.VERSION.SDK_INT>=31&&!exact(a))try{a.startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+a.getPackageName())));}catch(RuntimeException e){new AlertDialog.Builder(a).setMessage("Android Ayarlar → Uygulamalar → Özel erişim → Alarmlar ve hatırlatıcılar → ANITA.").setPositiveButton("Tamam",null).show();}
 }
 static void showSetup(Activity a){
  new AlertDialog.Builder(a).setTitle("ANITA · Hatırlatıcılar").setMessage(setupMessage(a))
   .setNeutralButton("Bildirim",(d,w)->notificationSettings(a))
   .setNegativeButton("Kesin alarm",(d,w)->alarmSettings(a))
   .setPositiveButton("Kapat",null).show();
 }
}
