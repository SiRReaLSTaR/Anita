package com.white.anita;

import android.content.*;
import android.os.*;
import android.widget.Toast;
import org.json.*;

/** No history, network requests, or automatic clipboard writes. */
final class PromptCard {
    static HoloCard view(Context c,String prompt,Runnable close){
        HoloCard card=new HoloCard(c,close,()->{
            try{
                ClipboardManager manager=c.getSystemService(ClipboardManager.class);
                ClipData data=ClipData.newPlainText("ANITA Prompt",prompt);
                if(Build.VERSION.SDK_INT>=33){PersistableBundle extras=new PersistableBundle();extras.putBoolean("android.content.extra.IS_SENSITIVE",true);data.getDescription().setExtras(extras);}
                manager.setPrimaryClip(data);Toast.makeText(c,"Prompt kopyalandı.",Toast.LENGTH_SHORT).show();
            }catch(RuntimeException ex){Toast.makeText(c,"Kopyalanamadı.",Toast.LENGTH_SHORT).show();}
        });
        try{card.render(new JSONObject().put("mode","prompt").put("turn",0).put("text",prompt));}
        catch(JSONException ex){throw new IllegalStateException(ex);}
        return card;
    }
    static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
}