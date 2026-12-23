package com.white.anita;

import android.content.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;

/** Grounded reply shown unchanged with Google's search suggestions. No history or storage. */
final class SearchCard {
    static LinearLayout view(Context c,SearchTurn.Result result,Runnable close){
        int pad=PromptCard.dp(c,16);
        LinearLayout card=new LinearLayout(c);card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(pad,pad,pad,pad);
        GradientDrawable bg=new GradientDrawable();bg.setColor(0xfff7f7fa);bg.setCornerRadius(PromptCard.dp(c,18));bg.setStroke(PromptCard.dp(c,1),0xffc1c5ce);
        card.setBackground(bg);card.setElevation(PromptCard.dp(c,8));
        TextView title=new TextView(c);title.setText(result.query.isEmpty()?"ANITA  ·  ARAMA":result.query);title.setTextColor(0xff161b24);title.setTextSize(15);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setMaxLines(2);
        card.addView(title);
        ScrollView scroll=new ScrollView(c);
        LinearLayout content=new LinearLayout(c);content.setOrientation(LinearLayout.VERTICAL);
        TextView body=new TextView(c);body.setText(result.text);body.setTextSize(15);body.setTextColor(0xff222832);body.setPadding(0,pad/2,0,pad/2);
        content.addView(body);
        for(SearchTurn.Source source:result.sources){
            TextView link=new TextView(c);link.setText("Kaynak: "+source.title);link.setTextSize(14);link.setTextColor(0xff1a56c4);link.setPadding(0,pad/2,0,pad/2);
            link.setOnClickListener(v->open(c,Uri.parse(source.url),close));
            content.addView(link);
        }
        scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        card.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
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
        Button dismiss=new Button(c);dismiss.setText("Kapat");dismiss.setAllCaps(false);dismiss.setOnClickListener(v->close.run());
        LinearLayout actions=new LinearLayout(c);actions.setGravity(Gravity.END);actions.addView(dismiss);
        card.addView(actions,new LinearLayout.LayoutParams(-1,-2));
        return card;
    }
    /** Closes the card first so it does not cover the page the user asked for. */
    private static void open(Context c,Uri uri,Runnable close){
        if(!"https".equals(uri.getScheme()))return;
        try{c.startActivity(new Intent(Intent.ACTION_VIEW,uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));new android.os.Handler(android.os.Looper.getMainLooper()).post(close);}
        catch(RuntimeException ex){Toast.makeText(c,"Bağlantı açılamadı.",Toast.LENGTH_SHORT).show();}
    }
}
