package com.white.anita;

import android.content.Context;
import org.json.*;

/** Searched reply: title, text and Kapat, filled while it arrives. No history or storage. */
final class SearchCard {
    final HoloCard card;
    /** Turn currently shown. */
    int turn=-1;
    SearchCard(Context c,Runnable close){card=new HoloCard(c,close,null);}
    void update(SearchTurn.Result result){
        turn=result.turn;
        try{card.render(new JSONObject().put("mode","search").put("turn",turn).put("title",result.query).put("text",result.text));}
        catch(JSONException ex){throw new IllegalStateException(ex);}
    }
}
