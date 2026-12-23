package com.white.anita;

import android.animation.ValueAnimator;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;

/** Grounded reply shown unchanged with Google's search suggestions. No history or storage. */
final class SearchCard {
    static LinearLayout view(Context c,SearchTurn.Result result,Runnable close){
        int pad=PromptCard.dp(c,16),edge=pad+PromptCard.dp(c,3);
        LinearLayout card=new LinearLayout(c);card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(edge,edge,edge,edge);
        Glass glass=new Glass(c.getResources().getDisplayMetrics().density);card.setBackground(glass);
        LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=new TextView(c);title.setText(result.query.isEmpty()?"ANITA  ·  ARAMA":result.query);title.setTextColor(0xff06182f);title.setTextSize(18);title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        Button dismiss=new Button(c);dismiss.setText("Kapat");dismiss.setAllCaps(false);dismiss.setTextColor(0xff06182f);dismiss.setTextSize(15);dismiss.setOnClickListener(v->close.run());
        GradientDrawable pill=new GradientDrawable();pill.setColor(0x99ffffff);pill.setCornerRadius(PromptCard.dp(c,24));pill.setStroke(PromptCard.dp(c,1),0xff0891b2);
        dismiss.setBackground(pill);dismiss.setStateListAnimator(null);
        LinearLayout.LayoutParams dismissLp=new LinearLayout.LayoutParams(-2,PromptCard.dp(c,48));dismissLp.leftMargin=pad/2;
        header.addView(dismiss,dismissLp);
        card.addView(header);
        ScrollView scroll=new ScrollView(c);
        LinearLayout content=new LinearLayout(c);content.setOrientation(LinearLayout.VERTICAL);
        TextView body=new TextView(c);body.setText(result.text);body.setTextSize(17);body.setTextColor(0xff0b1f3a);body.setLineSpacing(0,1.25f);body.setPadding(0,pad/2,0,pad/2);
        content.addView(body);
        for(SearchTurn.Source source:result.sources){
            TextView link=new TextView(c);link.setText("Kaynak: "+source.title);link.setTextSize(15);link.setTextColor(0xff0b57d0);link.setPadding(0,pad/2,0,pad/2);
            link.setOnClickListener(v->open(c,Uri.parse(source.url),close));
            content.addView(link);
        }
        scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        // Wraps a short reply; shrinks and scrolls a long one.
        card.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));
        WebView suggestions=new WebView(c);
        WebSettings settings=suggestions.getSettings();settings.setJavaScriptEnabled(false);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);
        suggestions.setBackgroundColor(0);
        suggestions.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest request){open(c,request.getUrl(),close);return true;}
        });
        suggestions.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View v){}
            @Override public void onViewDetachedFromWindow(View v){v.post(((WebView)v)::destroy);}
        });
        suggestions.loadDataWithBaseURL(null,result.html,"text/html","UTF-8",null);
        card.addView(suggestions,new LinearLayout.LayoutParams(-1,PromptCard.dp(c,64)));
        animateOpen(card,glass,PromptCard.dp(c,24));
        return card;
    }
    /** Fade and rise once, with one light sweep. Android's animator scale setting applies. */
    private static void animateOpen(View card,Glass glass,int rise){
        card.setAlpha(0);card.setTranslationY(rise);card.setScaleX(.96f);card.setScaleY(.96f);
        ValueAnimator sweep=ValueAnimator.ofFloat(0,1);sweep.setDuration(900);
        sweep.addUpdateListener(a->{glass.shine=(float)a.getAnimatedValue();glass.invalidateSelf();});
        card.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View v){
                v.animate().alpha(1).translationY(0).scaleX(1).scaleY(1).setDuration(260).setInterpolator(new android.view.animation.DecelerateInterpolator());
                sweep.start();
            }
            @Override public void onViewDetachedFromWindow(View v){sweep.cancel();}
        });
    }
    /** Ice-blue glass, holographic band and neon edge. No real blur: overlay windows cannot blur only themselves. */
    private static final class Glass extends Drawable{
        private final float d;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float shine;
        Glass(float density){d=density;}
        @Override public void draw(Canvas canvas){
            RectF r=new RectF(getBounds());r.inset(3*d,3*d);float radius=22*d;
            paint.setStyle(Paint.Style.FILL);paint.setColor(0xffffffff);
            paint.setShader(new LinearGradient(r.left,r.top,r.right,r.bottom,0xf2eef8ff,0xf2cfe6ff,Shader.TileMode.CLAMP));
            canvas.drawRoundRect(r,radius,radius,paint);
            paint.setShader(new LinearGradient(r.left,r.top,r.right,r.top+120*d,
                new int[]{0x0022d3ee,0x4022d3ee,0x40a78bfa,0x33f472b6,0x00f472b6},null,Shader.TileMode.CLAMP));
            canvas.drawRoundRect(r,radius,radius,paint);
            if(shine>0&&shine<1){
                float x=r.left+(r.width()+160*d)*shine-80*d;
                paint.setShader(new LinearGradient(x-80*d,r.top,x+80*d,r.top+60*d,
                    new int[]{0x00ffffff,0xb3ffffff,0x00ffffff},null,Shader.TileMode.CLAMP));
                canvas.drawRoundRect(r,radius,radius,paint);
            }
            paint.setShader(null);paint.setStyle(Paint.Style.STROKE);
            paint.setColor(0x5522d3ee);paint.setStrokeWidth(5*d);canvas.drawRoundRect(r,radius,radius,paint);
            paint.setColor(0xff22d3ee);paint.setStrokeWidth(1.5f*d);canvas.drawRoundRect(r,radius,radius,paint);
        }
        @Override public void setAlpha(int alpha){}
        @Override public void setColorFilter(ColorFilter filter){}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    /** Closes the card first so it does not cover the page the user asked for. */
    private static void open(Context c,Uri uri,Runnable close){
        if(!"https".equals(uri.getScheme()))return;
        try{c.startActivity(new Intent(Intent.ACTION_VIEW,uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));new android.os.Handler(android.os.Looper.getMainLooper()).post(close);}
        catch(RuntimeException ex){Toast.makeText(c,"Bağlantı açılamadı.",Toast.LENGTH_SHORT).show();}
    }
}
