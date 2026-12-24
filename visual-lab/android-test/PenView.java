package com.white.anita;

import android.content.Context;
import android.graphics.*;
import android.view.*;

/** Full-screen dim layer: drag one box, or cancel. It holds no picture of the screen. */
final class PenView extends View {
    interface Result{void done(int[] box);}
    private final Result result;
    private final int screenWidth,screenHeight;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF cancel=new RectF();
    private final int[] origin=new int[2];
    private float startX,startY,endX,endY;
    private boolean drawing,finished;

    PenView(Context c,int screenWidth,int screenHeight,Result result){
        super(c);this.screenWidth=screenWidth;this.screenHeight=screenHeight;this.result=result;
        setContentDescription("Kalem: parmağınla bir kutu çiz ya da İptal’e dokun");
    }
    private int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    private void finish(int[] box){if(!finished){finished=true;result.done(box);}}

    @Override public boolean onTouchEvent(MotionEvent e){
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                if(cancel.contains(e.getX(),e.getY())){finish(null);return true;}
                drawing=true;startX=endX=e.getRawX();startY=endY=e.getRawY();return true;
            case MotionEvent.ACTION_MOVE:
                if(drawing){endX=e.getRawX();endY=e.getRawY();invalidate();}return true;
            case MotionEvent.ACTION_UP:
                if(drawing)finish(PenBox.box(startX,startY,e.getRawX(),e.getRawY(),screenWidth,screenHeight,dp(24)));return true;
            case MotionEvent.ACTION_POINTER_DOWN:case MotionEvent.ACTION_CANCEL:
                finish(null);return true;
            default:return true;
        }
    }
    @Override protected void onDraw(Canvas canvas){
        getLocationOnScreen(origin);
        canvas.save();
        RectF box=new RectF(Math.min(startX,endX)-origin[0],Math.min(startY,endY)-origin[1],Math.max(startX,endX)-origin[0],Math.max(startY,endY)-origin[1]);
        if(drawing)canvas.clipOutRect(box);
        canvas.drawColor(0x66000000);
        canvas.restore();
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(0xff67e8f9);
        if(drawing)canvas.drawRect(box,paint);
        cancel.set(getWidth()/2f-dp(60),dp(48),getWidth()/2f+dp(60),dp(96));
        paint.setStyle(Paint.Style.FILL);paint.setColor(0xee04101f);canvas.drawRoundRect(cancel,dp(24),dp(24),paint);
        paint.setColor(0xffeafaff);paint.setTextSize(dp(15));paint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("İptal",cancel.centerX(),cancel.centerY()+dp(5),paint);
    }
}
