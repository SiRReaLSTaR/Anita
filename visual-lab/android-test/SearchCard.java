package com.white.anita;

import android.content.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;

/** Grounded reply shown unchanged with Google's search suggestions, filled while it arrives. No history or storage. */
final class SearchCard {
    private static final int INK=0xffeaf6ff,LINK=0xff7dd3fc;
    final LinearLayout root;
    /** Turn currently shown. */
    int turn=-1;
    private final Context c;private final Runnable close;
    private final TextView title,body;private final ScrollView scroll;private final LinearLayout sources;private final WebView suggestions;
    private final Typeface regular,semibold;
    private String html="";

    SearchCard(Context c,Runnable close){
        this.c=c;this.close=close;
        regular=c.getResources().getFont(R.font.ibm_plex_sans_regular);semibold=c.getResources().getFont(R.font.ibm_plex_sans_semibold);
        int pad=dp(16);
        root=new LinearLayout(c);root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(new Hologram(c,true));root.setPadding(pad,pad,pad,pad);

        LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);
        title=text(18,INK,semibold);title.setMaxLines(2);title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        Button dismiss=new Button(c);dismiss.setText("Kapat");dismiss.setAllCaps(false);dismiss.setTextColor(INK);dismiss.setTextSize(14);dismiss.setTypeface(semibold);
        dismiss.setBackground(new Hologram(c,false));dismiss.setStateListAnimator(null);dismiss.setPadding(dp(14),0,dp(14),0);dismiss.setOnClickListener(v->close.run());
        LinearLayout.LayoutParams dismissLp=new LinearLayout.LayoutParams(-2,dp(48));dismissLp.leftMargin=dp(8);
        header.addView(dismiss,dismissLp);
        root.addView(header);

        scroll=new ScrollView(c);
        LinearLayout content=new LinearLayout(c);content.setOrientation(LinearLayout.VERTICAL);
        body=text(16,INK,regular);body.setLineSpacing(0,1.25f);panel(body);
        content.addView(body);
        sources=new LinearLayout(c);sources.setOrientation(LinearLayout.VERTICAL);
        content.addView(sources);
        scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        // Wraps a short reply; shrinks and scrolls a long one.
        LinearLayout.LayoutParams scrollLp=new LinearLayout.LayoutParams(-1,-2,1);scrollLp.topMargin=dp(10);
        root.addView(scroll,scrollLp);

        suggestions=new WebView(c);
        WebSettings settings=suggestions.getSettings();settings.setJavaScriptEnabled(false);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);
        suggestions.setBackgroundColor(0);
        suggestions.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest request){open(c,request.getUrl(),close);return true;}
        });
        suggestions.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View v){}
            @Override public void onViewDetachedFromWindow(View v){v.post(((WebView)v)::destroy);}
        });
        LinearLayout.LayoutParams webLp=new LinearLayout.LayoutParams(-1,dp(64));webLp.topMargin=dp(8);
        root.addView(suggestions,webLp);
        animateOpen(root,dp(48));
    }
    /** Fills the card in place, so a growing reply neither flickers nor reloads the suggestions. */
    void update(SearchTurn.Result result){
        if(turn!=result.turn){turn=result.turn;scroll.scrollTo(0,0);sources.removeAllViews();}
        title.setText(result.query.isEmpty()?"ANITA  ·  ARAMA":result.query);
        body.setText(result.text);
        // Sources of one turn are only ever appended.
        for(int i=sources.getChildCount();i<result.sources.size();i++){
            SearchTurn.Source source=result.sources.get(i);
            TextView link=text(14,LINK,regular);link.setText("↗  "+source.title);link.setMinHeight(dp(48));link.setGravity(Gravity.CENTER_VERTICAL);panel(link);
            link.setOnClickListener(v->open(c,Uri.parse(source.url),close));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(8);
            sources.addView(link,lp);
        }
        if(!html.equals(result.html)){html=result.html;suggestions.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);}
    }
    private TextView text(int sp,int color,Typeface face){TextView v=new TextView(c);v.setTextSize(sp);v.setTextColor(color);v.setTypeface(face);return v;}
    private void panel(TextView v){v.setBackground(new Hologram(c,false));v.setPadding(dp(12),dp(10),dp(12),dp(10));}
    private int dp(int v){return PromptCard.dp(c,v);}
    /** Slides in from the right once. Android's animator scale setting applies. */
    private static void animateOpen(View card,int shift){
        card.setAlpha(0);card.setTranslationX(shift);
        card.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View v){v.animate().alpha(1).translationX(0).setDuration(260).setInterpolator(new android.view.animation.DecelerateInterpolator());}
            @Override public void onViewDetachedFromWindow(View v){}
        });
    }
    /** Navy glass with cyan neon. The frame has a double edge and HUD corners; a panel has one bright corner. */
    private static final class Hologram extends Drawable{
        private final float d;private final boolean frame;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        Hologram(Context c,boolean frame){d=c.getResources().getDisplayMetrics().density;this.frame=frame;}
        @Override public void draw(Canvas canvas){
            RectF r=new RectF(getBounds());r.inset((frame?3:1)*d,(frame?3:1)*d);float radius=(frame?14:10)*d;
            paint.setStyle(Paint.Style.FILL);paint.setColor(0xffffffff);
            if(frame)paint.setShader(new LinearGradient(r.left,r.top,r.right,r.bottom,0xe6081028,0xe612204a,Shader.TileMode.CLAMP));
            else paint.setColor(0x2638bdf8);
            canvas.drawRoundRect(r,radius,radius,paint);
            paint.setShader(null);paint.setStyle(Paint.Style.STROKE);
            if(frame){
                line(canvas,r,radius,0x3322d3ee,5);line(canvas,r,radius,0xff22d3ee,1.5f);
                RectF inner=new RectF(r);inner.inset(5*d,5*d);line(canvas,inner,radius-4*d,0x8022d3ee,1);
                paint.setColor(0xff67e8f9);paint.setStrokeWidth(3*d);
                float a=22*d;
                corner(canvas,r.left,r.top,a,a);corner(canvas,r.right,r.top,-a,a);corner(canvas,r.left,r.bottom,a,-a);corner(canvas,r.right,r.bottom,-a,-a);
            }else{
                line(canvas,r,radius,0x9922d3ee,1);
                paint.setColor(0xffa5f3fc);paint.setStrokeWidth(2*d);
                canvas.drawLine(r.left+radius,r.top,Math.min(r.left+radius+28*d,r.right-radius),r.top,paint);
            }
        }
        private void line(Canvas canvas,RectF r,float radius,int color,float width){paint.setColor(color);paint.setStrokeWidth(width*d);canvas.drawRoundRect(r,radius,radius,paint);}
        private void corner(Canvas canvas,float x,float y,float dx,float dy){canvas.drawLine(x,y,x+dx,y,paint);canvas.drawLine(x,y,x,y+dy,paint);}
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
