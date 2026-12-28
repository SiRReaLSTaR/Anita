package com.white.anita;

import android.content.*;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import org.json.JSONObject;

/** The frame both cards share: assets/card.html. Offline page; text reaches it only as JSON and is set as textContent. */
final class HoloCard {
    interface Height{void accept(int px);}
    final WebView view;
    /** Set by the window owner; receives the content height in pixels after each render. */
    Height height;
    private String data;
    private boolean loaded,gone,shown;

    HoloCard(Context c,Runnable close,Runnable copy){
        view=new WebView(c);
        WebSettings settings=view.getSettings();settings.setJavaScriptEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setBlockNetworkLoads(true);
        view.setBackgroundColor(0);view.setAlpha(0);
        view.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest request){
                String url=request.getUrl().toString();
                if("anita://close".equals(url))close.run();else if("anita://copy".equals(url)&&copy!=null)copy.run();
                else if("anita://source/weather".equals(url))openSource(c,"https://open-meteo.com/");
                else if("anita://source/rates".equals(url))openSource(c,"https://www.exchangerate-api.com/");
                return true;
            }
            @Override public void onPageFinished(WebView v,String url){loaded=true;push();}
            @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail){close.run();return true;}
        });
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){
            @Override public void onViewAttachedToWindow(View v){}
            @Override public void onViewDetachedFromWindow(View v){gone=true;v.post(((WebView)v)::destroy);}
        });
        view.loadUrl("file:///android_asset/card.html");
    }
    private static void openSource(Context context,String url){
        Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try{context.startActivity(intent);}catch(ActivityNotFoundException ignored){}
    }

    void render(JSONObject value){data=value.toString();push();}
    void showFact(JSONObject card){render(card);}
    private void push(){
        if(!loaded||gone||data==null)return;
        view.evaluateJavascript("render("+data+")",this::report);
        // Once more after the font and first layout have settled.
        view.postDelayed(()->{if(!gone)view.evaluateJavascript("measure()",this::report);},150);
    }
    private void report(String css){
        if(gone||height==null)return;
        int px;
        try{px=Math.round(Float.parseFloat(css)*view.getResources().getDisplayMetrics().density);}catch(RuntimeException ex){return;}
        if(px<=0)return;
        height.accept(px);
        if(!shown){shown=true;view.setTranslationX(PromptCard.dp(view.getContext(),48));view.animate().alpha(1).translationX(0).setDuration(260).setInterpolator(new android.view.animation.DecelerateInterpolator());}
    }
}
