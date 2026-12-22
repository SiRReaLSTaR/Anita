package com.white.anita;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.*;
import android.media.AudioManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import java.util.Locale;

final class TabletSystem {
    static final class Result {
        final boolean success,speak; final String text;
        Result(boolean success,boolean speak,String text){this.success=success;this.speak=speak;this.text=text;}
    }
    static Result ok(String text){return new Result(true,true,text);}
    static Result error(String text){return new Result(false,true,text);}
    static Result silent(){return new Result(true,false,null);}
    static Result run(Context c,SystemCommand cmd){
        KeyguardManager lock=c.getSystemService(KeyguardManager.class);
        PowerManager power=c.getSystemService(PowerManager.class);
        if(lock!=null&&lock.isKeyguardLocked()||power!=null&&!power.isInteractive())return error("Önce tabletin kilidini aç.");
        try{
            switch(cmd.kind){
                case HOME:return global(AccessibilityService.GLOBAL_ACTION_HOME,"Ana ekrana dönüldü.");
                case BACK:return global(AccessibilityService.GLOBAL_ACTION_BACK,"Geri gidildi.");
                case RECENTS:return global(AccessibilityService.GLOBAL_ACTION_RECENTS,"Son uygulamalar açıldı.");
                case NOTIFICATIONS:return global(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS,"Bildirim paneli açıldı.");
                case DISMISS_NOTIFICATIONS:
                    if(Build.VERSION.SDK_INT<31)return error("Bu Android sürümü paneli doğrudan kapatmayı desteklemiyor.");
                    return global(AccessibilityService.GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE,"Bildirim paneli kapatıldı.");
                case QUICK_SETTINGS:return global(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS,"Hızlı ayarlar açıldı.");
                case LOCK:
                    if(Build.VERSION.SDK_INT<28)return error("Bu Android sürümünde ekranı kilitleyemiyorum.");
                    return global(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN,null);
                case VOLUME_UP:case VOLUME_DOWN:case VOLUME_SET:case VOLUME_MUTE:case VOLUME_RESTORE:
                    return volume(c,cmd);
                case BRIGHT_UP:case BRIGHT_DOWN:case BRIGHT_SET:case BRIGHT_AUTO:
                    return brightness(c,cmd);
                case BRIGHT_PERMISSION:return permission(c);
                case WIFI_SETTINGS:return settings(c,Settings.ACTION_WIFI_SETTINGS,"Wi-Fi ayarları açıldı.");
                case BLUETOOTH_SETTINGS:return settings(c,Settings.ACTION_BLUETOOTH_SETTINGS,"Bluetooth ayarları açıldı.");
                case BATTERY:
                    BatteryManager battery=c.getSystemService(BatteryManager.class);
                    int level=battery==null?-1:battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                    return level>=0&&level<=100?ok("Şarjın yüzde "+level+"."):error("Pil yüzdesi okunamadı.");
                case STORAGE:
                    StatFs stat=new StatFs(android.os.Environment.getDataDirectory().getPath());
                    return ok("Kullanılabilir depolama "+String.format(Locale.forLanguageTag("tr-TR"),"%.1f",stat.getAvailableBytes()/1e9)+" gigabayt.");
                case INVALID_PERCENT:return error("Yüzde sıfır ile yüz arasında bir değer söyle.");
            }
        }catch(SecurityException e){return error("Android bu komut için izin istiyor.");}
        catch(RuntimeException e){return error("Android bu komutu tamamlayamadı.");}
        return error("Bu komut desteklenmiyor.");
    }
    private static Result global(int action,String spoken){
        AnitaScreen service=AnitaScreen.active;
        if(service==null)return error("ANITA’da Ekran komutları iznini aç.");
        if(!service.systemAction(action))return error("Android bu ekran komutunu şu anda uygulayamadı.");
        return spoken==null?silent():ok(spoken);
    }
    private static Result volume(Context c,SystemCommand cmd){
        AudioManager audio=c.getSystemService(AudioManager.class);
        if(audio==null||audio.isVolumeFixed())return error("Bu cihazın medya ses düzeyi değiştirilemiyor.");
        int stream=AudioManager.STREAM_MUSIC,max=audio.getStreamMaxVolume(stream),current=audio.getStreamVolume(stream);
        if(max<=0)return error("Medya ses düzeyi okunamadı.");
        SharedPreferences p=c.getSharedPreferences("anita_device_controls",Context.MODE_PRIVATE);
        int target=current;
        switch(cmd.kind){
            case VOLUME_UP: target=Math.min(max,current+1);break;
            case VOLUME_DOWN:target=Math.max(0,current-1);break;
            case VOLUME_SET:target=Math.round(max*cmd.percent/100f);break;
            case VOLUME_MUTE:target=0;break;
            case VOLUME_RESTORE:if(current==0)target=Math.max(1,Math.min(max,p.getInt("last_volume",Math.max(1,max/2))));break;
            default:break;
        }
        if(current>0&&target==0)p.edit().putInt("last_volume",current).apply();
        audio.setStreamVolume(stream,target,0);
        int actual=audio.getStreamVolume(stream);
        if(actual!=target)return error("Android ses düzeyini sınırladı. Medya sesi yüzde "+Math.round(actual*100f/max)+".");
        // No spoken reply on mute; a toast confirms without restoring sound.
        return new Result(true,actual!=0,"Medya sesi yüzde "+Math.round(actual*100f/max)+".");
    }
    private static Result brightness(Context c,SystemCommand cmd){
        if(!Settings.System.canWrite(c))return permission(c);
        ContentResolver cr=c.getContentResolver();
        int oldMode=Settings.System.getInt(cr,Settings.System.SCREEN_BRIGHTNESS_MODE,0);
        if(cmd.kind==SystemCommand.Kind.BRIGHT_AUTO){
            if(!Settings.System.putInt(cr,Settings.System.SCREEN_BRIGHTNESS_MODE,Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC))
                return error("Otomatik parlaklık açılamadı.");
            return Settings.System.getInt(cr,Settings.System.SCREEN_BRIGHTNESS_MODE,0)==Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                ?ok("Otomatik parlaklık açıldı."):error("Otomatik parlaklık doğrulanamadı.");
        }
        int before=Settings.System.getInt(cr,Settings.System.SCREEN_BRIGHTNESS,128);
        // Keep minimum brightness usable so accidental speech cannot black out the tablet.
        int pct=cmd.kind==SystemCommand.Kind.BRIGHT_SET?cmd.percent:Math.round(before*100f/255)+(cmd.kind==SystemCommand.Kind.BRIGHT_UP?10:-10);
        pct=Math.max(5,Math.min(100,pct));
        int target=Math.round(pct*255f/100);
        if(!Settings.System.putInt(cr,Settings.System.SCREEN_BRIGHTNESS_MODE,Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL))
            return error("Manuel parlaklık açılamadı.");
        if(!Settings.System.putInt(cr,Settings.System.SCREEN_BRIGHTNESS,target)){
            Settings.System.putInt(cr,Settings.System.SCREEN_BRIGHTNESS_MODE,oldMode);
            return error("Ekran parlaklığı değiştirilemedi.");
        }
        int actual=Math.round(Settings.System.getInt(cr,Settings.System.SCREEN_BRIGHTNESS,before)*100f/255);
        return ok("Ekran parlaklığı yüzde "+actual+".");
    }
    static Result permission(Context c){
        if(Settings.System.canWrite(c))return ok("Parlaklık izni zaten açık. Komutunu söyle.");
        Intent i=new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,Uri.parse("package:"+c.getPackageName())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try{c.startActivity(i);return new Result(false,true,"Parlaklık için sistem ayarlarını değiştirme iznini aç. Sonra komutu tekrar söyle.");}
        catch(RuntimeException e){return error("Ayarlardan ANITA için sistem ayarlarını değiştirme iznini aç.");}
    }
    private static Result settings(Context c,String action,String spoken){
        try{c.startActivity(new Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));return ok(spoken);}
        catch(RuntimeException e){return error("İlgili Android ayarı açılamadı.");}
    }
}
