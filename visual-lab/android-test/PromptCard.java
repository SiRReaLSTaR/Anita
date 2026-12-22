package com.white.anita;

import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;

/** No history, network requests, HTML, or automatic clipboard writes. */
final class PromptCard {
    static LinearLayout view(Context c,String prompt,Runnable close){
        int pad=dp(c,16);
        LinearLayout card=new LinearLayout(c);card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(pad,pad,pad,pad);
        GradientDrawable bg=new GradientDrawable();bg.setColor(0xfff7f7fa);bg.setCornerRadius(dp(c,18));bg.setStroke(dp(c,1),0xffc1c5ce);
        card.setBackground(bg);card.setElevation(dp(c,8));
        TextView title=new TextView(c);title.setText("ANITA  ·  PROMPT");title.setTextColor(0xff161b24);title.setTextSize(15);title.setTypeface(null,android.graphics.Typeface.BOLD);
        card.addView(title);
        ScrollView scroll=new ScrollView(c);scroll.setFillViewport(false);
        TextView body=new TextView(c);body.setText(prompt);body.setTextSize(15);body.setTextColor(0xff222832);body.setPadding(0,pad/2,0,pad/2);
        scroll.addView(body,new ScrollView.LayoutParams(-1,-2));
        card.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout actions=new LinearLayout(c);actions.setGravity(Gravity.END);
        Button copy=new Button(c);copy.setText("Kopyala");copy.setAllCaps(false);
        copy.setOnClickListener(v->{
            try{
                ClipboardManager manager=c.getSystemService(ClipboardManager.class);
                ClipData data=ClipData.newPlainText("ANITA Prompt",prompt);
                if(Build.VERSION.SDK_INT>=33){PersistableBundle extras=new PersistableBundle();extras.putBoolean("android.content.extra.IS_SENSITIVE",true);data.getDescription().setExtras(extras);}
                manager.setPrimaryClip(data);Toast.makeText(c,"Prompt kopyalandı.",Toast.LENGTH_SHORT).show();
            }catch(RuntimeException ex){Toast.makeText(c,"Kopyalanamadı.",Toast.LENGTH_SHORT).show();}
        });
        Button dismiss=new Button(c);dismiss.setText("Kapat");dismiss.setAllCaps(false);dismiss.setOnClickListener(v->close.run());
        actions.addView(copy);actions.addView(dismiss);card.addView(actions,new LinearLayout.LayoutParams(-1,-2));
        return card;
    }
    static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
}