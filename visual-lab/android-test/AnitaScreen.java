package com.white.anita;

import android.accessibilityservice.*;
import android.app.KeyguardManager;
import android.graphics.Path;
import android.graphics.Rect;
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
                if(command!=null&&command!=ScreenCommand.SHOT&&!p.equals(target))finish(null);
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
        finish(null);if(active==this)active=null;super.onDestroy();
    }

    boolean running(){return command!=null;}
    void cancel(){finish(null);}
    void run(ScreenCommand next,Client owner){
        if(running()||!owner.canAct()||!unlocked()){owner.done(null);return;}
        if(next!=ScreenCommand.SHOT&&!safePage(foreground)){
            owner.done("Önce kaydırmak istediğin uygulamayı aç.");
            return;
        }
        if(next==ScreenCommand.SHOT&&Build.VERSION.SDK_INT<28){
            owner.done("Bu Android sürümü ekran görüntüsü komutunu desteklemiyor.");
            return;
        }
        command=next;client=owner;target=foreground;attempts=0;edge=false;
        final int ticket=++generation;
        if(next==ScreenCommand.SHOT){
            owner.hideForScreenshot(true);
            main.postDelayed(()->{
                if(ticket!=generation)return;
                if(!canContinue()||!target.equals(foreground)){finish(null);return;}
                boolean accepted=performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT);
                main.postDelayed(()->{
                    if(ticket==generation)finish(accepted?null:"Android ekran görüntüsü alamadı.");
                },accepted?850:0);
            },210);
        }else swipe(ticket);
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
        return client!=null&&client.canAct()&&unlocked()&&(command==ScreenCommand.SHOT||
            (safePage(foreground)&&target.equals(foreground)));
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
        attempts++;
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
