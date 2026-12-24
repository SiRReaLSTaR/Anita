package com.white.anita;

import android.accessibilityservice.*;
import android.app.KeyguardManager;
import android.graphics.Bitmap;
import android.hardware.HardwareBuffer;
import java.util.concurrent.*;
import android.os.*;
import android.view.Display;
import android.view.accessibility.AccessibilityEvent;

public final class AnitaScreen extends AccessibilityService {
    interface Client {
        boolean canAct();
        void hideForScreenshot(boolean hide);
        void done(String message);
        /** In-memory kinds only: an in-memory JPEG, delivered after done(null). Never written to storage. */
        default void image(byte[] jpeg){}
        /** PEN only: the box as PenBox.box() gave it. Nothing outside it is encoded. */
        default int[] crop(){return null;}
    }
    static AnitaScreen active;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService images=Executors.newSingleThreadExecutor();
    private String foreground="",target="";
    private ScreenCommand command;
    private Client client;
    private int generation;

    @Override protected void onServiceConnected(){super.onServiceConnected();active=this;}
    @Override public void onAccessibilityEvent(AccessibilityEvent e){
        final CharSequence pkg=e.getPackageName();
        if(pkg==null)return;
        String p=pkg.toString();
        if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED&&!p.equals(getPackageName()))foreground=p;
    }
    @Override public void onInterrupt(){finish(null);}
    @Override public boolean onUnbind(android.content.Intent i){
        finish(null);
        if(active==this)active=null;
        return super.onUnbind(i);
    }
    @Override public void onDestroy(){
        finish(null);if(active==this)active=null;images.shutdown();super.onDestroy();
    }

    // Only a fixed list of user-spoken global navigation actions; no window-content or gesture access.
    boolean systemAction(int action){
        if(running()||!unlocked())return false;
        switch(action){
            case GLOBAL_ACTION_HOME:case GLOBAL_ACTION_BACK:case GLOBAL_ACTION_RECENTS:
            case GLOBAL_ACTION_NOTIFICATIONS:case GLOBAL_ACTION_QUICK_SETTINGS:
            case GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE:case GLOBAL_ACTION_LOCK_SCREEN:
                return performGlobalAction(action);
            default:return false;
        }
    }
    boolean running(){return command!=null;}
    boolean blocked(){return PenBox.blocked(foreground);}
    void cancel(){finish(null);}
    void run(ScreenCommand next,Client owner){
        if(running()||!owner.canAct()||!unlocked()){owner.done(null);return;}
        if(next==ScreenCommand.SHARE){
            owner.done(LocalScreenshots.share(this));
            return;
        }
        if(Build.VERSION.SDK_INT<28){
            owner.done("Bu Android sürümü ekran görüntüsü komutunu desteklemiyor.");
            return;
        }
        if(next.inMemory()&&Build.VERSION.SDK_INT<30){
            owner.done("Ekrana bakmak için Android 11 veya üstü gerekiyor.");
            return;
        }
        if(next==ScreenCommand.PEN&&blocked()){owner.done("Banka, ödeme ve şifre uygulamalarında kalem görüntü almaz.");return;}
        command=next;client=owner;target=foreground;
        final int ticket=++generation;
        owner.hideForScreenshot(true);
        main.postDelayed(()->capture(ticket),225);
    }

    private void capture(int ticket){
        if(ticket!=generation)return;
        if(!canContinue()||!target.equals(foreground)){finish(null);return;}
        if(Build.VERSION.SDK_INT<30){
            boolean accepted=performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT);
            main.postDelayed(()->{
                if(ticket==generation)finish(accepted?"Bu Android’de görüntüyü Galeri’den paylaşabilirsin.":"Android ekran görüntüsü alamadı.");
            },accepted?850:0);
            return;
        }
        final boolean look=command.inMemory();
        // Small text needs more pixels than a description does.
        final boolean detail=command==ScreenCommand.TRANSLATE||command==ScreenCommand.PEN;
        final int side=detail?1920:1280,quality=detail?90:80;
        final boolean boxed=command==ScreenCommand.PEN;
        final int[] box=boxed?client.crop():null;
        if(boxed&&box==null){finish(null);return;}
        main.postDelayed(()->{if(ticket==generation)finish("Ekran görüntüsü zamanında alınamadı.");},7500);
        try{
            takeScreenshot(Display.DEFAULT_DISPLAY,getMainExecutor(),new TakeScreenshotCallback(){
                @Override public void onSuccess(ScreenshotResult result){
                    if(ticket!=generation){result.getHardwareBuffer().close();return;}
                    try{
                        images.execute(()->{
                            boolean ok=false;
                            byte[] shot=null;
                            try(HardwareBuffer buffer=result.getHardwareBuffer()){
                                Bitmap hardware=Bitmap.wrapHardwareBuffer(buffer,result.getColorSpace());
                                if(hardware!=null){
                                    try{
                                        Bitmap readable=hardware.copy(Bitmap.Config.ARGB_8888,false);
                                        if(readable!=null){
                                            try{
                                                if(box!=null){
                                                    int[] c=PenBox.crop(box,readable.getWidth(),readable.getHeight());
                                                    Bitmap part=Bitmap.createBitmap(readable,c[0],c[1],c[2],c[3]);
                                                    try{shot=jpeg(part,side,quality);}finally{if(part!=readable)part.recycle();}
                                                }
                                                else if(look)shot=jpeg(readable,side,quality);else LocalScreenshots.save(AnitaScreen.this,readable);
                                                ok=true;
                                            }
                                            finally{readable.recycle();}
                                        }
                                    }finally{hardware.recycle();}
                                }
                            }catch(java.io.IOException|RuntimeException e){android.util.Log.w("AnitaScreen","Screenshot save failed: "+e.getClass().getSimpleName());}
                            final boolean saved=ok;
                            final byte[] image=shot;
                            main.post(()->{
                                if(ticket!=generation)return;
                                if(!look){finish(saved?"Ekran görüntüsü Galeri’ye kaydedildi.":"Ekran görüntüsü kaydedilemedi.");return;}
                                if(!saved){finish("Ekran görüntüsü alınamadı.");return;}
                                Client owner=client;
                                finish(null);
                                owner.image(image);
                            });
                        });
                    }catch(RejectedExecutionException e){
                        result.getHardwareBuffer().close();finish("Ekran görüntüsü kaydedilemedi.");
                    }
                }
                @Override public void onFailure(int code){
                    if(ticket!=generation)return;
                    finish(code==ERROR_TAKE_SCREENSHOT_SECURE_WINDOW?"Bu uygulama ekran görüntüsünü engelliyor.":
                        "Android ekran görüntüsünü alamadı ("+code+").");
                }
            });
        }catch(SecurityException e){finish("ANITA Ekran Komutları iznini kontrol et.");}
    }

    private static byte[] jpeg(Bitmap full,int side,int quality){
        float scale=Math.min(1f,(float)side/Math.max(full.getWidth(),full.getHeight()));
        Bitmap small=Bitmap.createScaledBitmap(full,Math.round(full.getWidth()*scale),Math.round(full.getHeight()*scale),true);
        java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();
        boolean ok=small.compress(Bitmap.CompressFormat.JPEG,quality,out);
        if(small!=full)small.recycle();
        if(!ok)throw new IllegalStateException("JPEG");
        return out.toByteArray();
    }

    private boolean unlocked(){
        return getSystemService(PowerManager.class).isInteractive()
            &&!getSystemService(KeyguardManager.class).isKeyguardLocked();
    }
    private boolean canContinue(){return client!=null&&client.canAct()&&unlocked();}
    private void finish(String message){
        Client done=client;
        final boolean shot=command==ScreenCommand.SHOT||command!=null&&command.inMemory();
        generation++;command=null;client=null;main.removeCallbacksAndMessages(null);
        if(done!=null){
            if(shot)done.hideForScreenshot(false);
            done.done(message);
        }
    }
}
