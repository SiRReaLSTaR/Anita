package com.white.anita;

import android.content.Context;
import org.json.*;

/** A reply: title, text and Kapat, filled while it arrives. No history or storage. */
final class SearchCard {
    final HoloCard card;
    /** Turn currently shown. */
    int turn=-1;
    /** What the user asked; the title until a search query arrives. */
    private final String question;
    SearchCard(Context c,String question,Runnable close){this.question=question;card=new HoloCard(c,close,null);}
    void update(SearchTurn.Result result){
        turn=result.turn;
        try{card.render(new JSONObject().put("mode","search").put("turn",turn).put("title",result.query.isEmpty()?question:result.query).put("text",result.text));}
        catch(JSONException ex){throw new IllegalStateException(ex);}
    }
}
