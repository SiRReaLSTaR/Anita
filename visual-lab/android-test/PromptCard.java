package com.white.anita;

import android.content.*;
import android.os.*;
import android.widget.Toast;
import org.json.*;

/** No history, network requests, or automatic clipboard writes. */
final class PromptCard {
    static HoloCard view(Context c,String prompt,Runnable close){return view(c,"prompt","",prompt,close);}
    /** mode "prompt" or "pen": text with Kopyala and Kapat. */
    static HoloCard view(Context c,String mode,String title,String text,Runnable close){
        HoloCard card=new HoloCard(c,close,()->{
            try{
                ClipboardManager manager=c.getSystemService(ClipboardManager.class);
                ClipData data=ClipData.newPlainText("ANITA",text);
                if(Build.VERSION.SDK_INT>=33){PersistableBundle extras=new PersistableBundle();extras.putBoolean("android.content.extra.IS_SENSITIVE",true);data.getDescription().setExtras(extras);}
                manager.setPrimaryClip(data);Toast.makeText(c,"Kopyalandı.",Toast.LENGTH_SHORT).show();
            }catch(RuntimeException ex){Toast.makeText(c,"Kopyalanamadı.",Toast.LENGTH_SHORT).show();}
        });
        try{card.render(new JSONObject().put("mode",mode).put("turn",0).put("title",title).put("text",text));}
        catch(JSONException ex){throw new IllegalStateException(ex);}
        return card;
    }
    static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
}