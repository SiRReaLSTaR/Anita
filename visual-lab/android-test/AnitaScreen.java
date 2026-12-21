package com.white.anita;

import android.accessibilityservice.*;
import android.app.KeyguardManager;
import android.graphics.Path;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.view.accessibility.AccessibilityNodeInfo;
import android.hardware.HardwareBuffer;
import java.util.ArrayDeque;
import java.util.concurrent.*;
import android.hardware.display.DisplayManager;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.accessibility.AccessibilityEvent;
import java.util.Locale;

public final class AnitaScreen extends AccessibilityService {
    interface Client {
        boolean canAct();
        Rect overlayBounds();
        void hideForScreenshot(boolean hide);
        void done(String message);
    }
    static AnitaScreen active;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService images=Executors.newSingleThreadExecutor();
    private String foreground="",target="";
    private ScreenCommand command;
    private Client client;
    private int generation,attempts;
    private boolean edge;

    @Override protected void onServiceConnected(){super.onServiceConnected();active=this;}
    @Override public void onAccessibilityEvent(AccessibilityEvent e){
        final CharSequence pkg=e.getPackageName();
        if(pkg==null)return;
        String p=pkg.toString();
        if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED){
            if(!p.equals(getPackageName())){
                foreground=p;
                if(command!=null&&command!=ScreenCommand.SHOT&&command!=ScreenCommand.SHARE&&!p.equals(target))finish(null);
            }
        }else if(e.getEventType()==AccessibilityEvent.TYPE_VIEW_SCROLLED&&command!=null&&p.equals(target)){
            if(command.boundary(e.getScrollY(),e.getMaxScrollY()))edge=true;
        }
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

    boolean running(){return command!=null;}
    void cancel(){finish(null);}
    void run(ScreenCommand next,Client owner){
        if(running()||!owner.canAct()||!unlocked()){owner.done(null);return;}
        if(next==ScreenCommand.SHARE){
            owner.done(LocalScreenshots.share(this));
            return;
        }
        String current=currentPackage();
        if(next!=ScreenCommand.SHOT&&!safePage(current)){
            owner.done("Kaydırmak istediğin uygulamayı öne getir.");
            return;
        }
        if(next==ScreenCommand.SHOT&&Build.VERSION.SDK_INT<28){
            owner.done("Bu Android sürümü ekran görüntüsü komutunu desteklemiyor.");
            return;
        }
        command=next;client=owner;target=current;attempts=0;edge=false;
        final int ticket=++generation;
        if(next==ScreenCommand.SHOT){
            owner.hideForScreenshot(true);
            main.postDelayed(()->capture(ticket),225);
        }else swipe(ticket);
    }

    private String currentPackage(){
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null)return foreground;
        try{
            CharSequence p=root.getPackageName();
            if(p!=null&&!p.toString().equals(getPackageName()))return p.toString();
            return foreground;
        }finally{root.recycle();}
    }

    private void capture(int ticket){
        if(ticket!=generation)return;
        if(!canContinue()||!target.equals(currentPackage())){finish(null);return;}
        if(Build.VERSION.SDK_INT<30){
            boolean accepted=performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT);
            main.postDelayed(()->{
                if(ticket==generation)finish(accepted?"Bu Android’de görüntüyü Galeri’den paylaşabilirsin.":"Android ekran görüntüsü alamadı.");
            },accepted?850:0);
            return;
        }
        main.postDelayed(()->{if(ticket==generation)finish("Ekran görüntüsü zamanında alınamadı.");},7500);
        try{
            takeScreenshot(Display.DEFAULT_DISPLAY,getMainExecutor(),new TakeScreenshotCallback(){
                @Override public void onSuccess(ScreenshotResult result){
                    if(ticket!=generation){result.getHardwareBuffer().close();return;}
                    try{
                        images.execute(()->{
                            boolean ok=false;
                            try(HardwareBuffer buffer=result.getHardwareBuffer()){
                                Bitmap hardware=Bitmap.wrapHardwareBuffer(buffer,result.getColorSpace());
                                if(hardware!=null){
                                    try{
                                        Bitmap readable=hardware.copy(Bitmap.Config.ARGB_8888,false);
                                        if(readable!=null){
                                            try{LocalScreenshots.save(AnitaScreen.this,readable);ok=true;}
                                            finally{readable.recycle();}
                                        }
                                    }finally{hardware.recycle();}
                                }
                            }catch(java.io.IOException|RuntimeException e){android.util.Log.w("AnitaScreen","Screenshot save failed: "+e.getClass().getSimpleName());}
                            final boolean saved=ok;
                            main.post(()->{
                                if(ticket==generation)finish(saved?"Ekran görüntüsü Galeri’ye kaydedildi.":"Ekran görüntüsü kaydedilemedi.");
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

    private boolean unlocked(){
        return getSystemService(PowerManager.class).isInteractive()
            &&!getSystemService(KeyguardManager.class).isKeyguardLocked();
    }
    private boolean safePage(String pkg){
        String p=pkg.toLowerCase(Locale.ROOT);
        return !p.isEmpty()&&!p.contains("launcher")&&!p.contains("permissioncontroller")
            &&!p.equals("com.android.systemui")&&!p.equals("com.android.settings");
    }
    private boolean canContinue(){
        if(client==null||!client.canAct()||!unlocked())return false;
        if(command==ScreenCommand.SHOT)return true;
        String current=currentPackage();
        return safePage(current)&&target.equals(current);
    }
    private void swipe(int ticket){
        if(ticket!=generation)return;
        if(!canContinue()){finish(null);return;}
        if(edge){finish(null);return;}
        if(attempts>=ScreenCommand.MAX_SWIPE){
            finish("Bu turda daha fazla kaydırmadım. Gerekirse komutu tekrarla.");
            return;
        }
        Display d=getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY);
        if(d==null){finish("Android ekranına erişilemedi.");return;}
        DisplayMetrics m=new DisplayMetrics();d.getRealMetrics(m);
        attempts++;
        if(tryNativeScroll(m.widthPixels,m.heightPixels)){
            if(command.longMove())main.postDelayed(()->swipe(ticket),360);
            else finish(null);
            return;
        }
        Rect avatar=client.overlayBounds();
        int x=Math.round(m.widthPixels*.51f);
        if(avatar!=null&&x>=avatar.left-12&&x<=avatar.right+12){
            x=Math.round(m.widthPixels*(avatar.centerX()>m.widthPixels*.50f?.28f:.73f));
        }
        float upper=m.heightPixels*.22f,lower=m.heightPixels*.79f;
        Path path=new Path();
        path.moveTo(x,command.down()?lower:upper);
        path.lineTo(x,command.down()?upper:lower);
        long ms=command.longMove()?166:300;
        GestureDescription.Builder builder=new GestureDescription.Builder();
        if(Build.VERSION.SDK_INT>=30)builder.setDisplayId(d.getDisplayId());
        builder.addStroke(new GestureDescription.StrokeDescription(path,0,ms));
        boolean accepted=dispatchGesture(builder.build(),new GestureResultCallback(){
            @Override public void onCompleted(GestureDescription g){
                if(ticket!=generation)return;
                if(command.longMove())main.postDelayed(()->swipe(ticket),470);
                else finish(null);
            }
            @Override public void onCancelled(GestureDescription g){
                if(ticket==generation)finish(null);
            }
        },main);
        if(!accepted)finish("Android bu ekranda kaydırmayı başlatamadı.");
    }
    // Only geometry and supported scroll actions are inspected. Never read node text or descriptions.
    private boolean tryNativeScroll(int width,int height){
        AccessibilityNodeInfo start=getRootInActiveWindow();
        if(start==null)return false;
        ArrayDeque<AccessibilityNodeInfo> queue=new ArrayDeque<>();
        queue.add(start);
        AccessibilityNodeInfo choice=null;
        long best=-1;
        int dir=command.down()?AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_DOWN.getId():
            AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_UP.getId();
        int sequential=command.down()?AccessibilityNodeInfo.ACTION_SCROLL_FORWARD:AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD;
        int choiceAction=0,examined=0;
        Rect r=new Rect();
        try{
            while(!queue.isEmpty()&&examined++<140){
                AccessibilityNodeInfo n=queue.remove();
                try{
                    if(n.isVisibleToUser()&&n.isScrollable()){
                        n.getBoundsInScreen(r);
                        long area=(long)r.width()*r.height();
                        if(r.width()>=width*.27f&&r.height()>=height*.25f){
                            int action=0;
                            for(AccessibilityNodeInfo.AccessibilityAction candidate:n.getActionList()){
                                if(candidate.getId()==dir){action=dir;break;}
                                if(candidate.getId()==sequential)action=sequential;
                            }
                            if(action!=0&&area>best){
                                if(choice!=null)choice.recycle();
                                choice=AccessibilityNodeInfo.obtain(n);
                                best=area;choiceAction=action;
                            }
                        }
                    }
                    for(int i=0;i<n.getChildCount()&&queue.size()<140;i++){
                        AccessibilityNodeInfo child=n.getChild(i);
                        if(child!=null)queue.add(child);
                    }
                }finally{n.recycle();}
            }
            return choice!=null&&choice.performAction(choiceAction);
        }catch(RuntimeException e){return false;}
        finally{
            if(choice!=null)choice.recycle();
            for(AccessibilityNodeInfo n:queue)n.recycle();
        }
    }

    private void finish(String message){
        Client done=client;
        final boolean shot=command==ScreenCommand.SHOT;
        generation++;command=null;client=null;main.removeCallbacksAndMessages(null);
        if(done!=null){
            if(shot)done.hideForScreenshot(false);
            done.done(message);
        }
    }
}
