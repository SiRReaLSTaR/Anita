package com.white.anita;

/** Ephemeral prompt-only transcription; ordinary replies never reach the UI or storage. */
final class LivePrompt {
    private String input="",output="",last="";
    private boolean requested,complete,inputOverflow,outputOverflow;
    static boolean request(String raw){
        String s=LiveModeCommand.normalized(raw);
        if(s.isEmpty()||s.matches(".*\\b(?:nedir|ne demek|ne ise yarar|olusturma|hazirlama|yazma)\\b.*"))return false;
        return s.matches(".*\\b(?:prompt(?:u|unu|um|uma|lar)?|promt(?:u|unu)?|istem)\\b.*")
            &&s.matches(".*\\b(?:yaz|yazar|yazabilir|hazirla|hazirlar|hazirlayabilir|olustur|olusturur|olusturabilir|ver|verir|verebilir|cevir|duzenle|lazim|istiyorum|yap|yapar|yapabilir)\\b.*");
    }
    static boolean show(String raw){
        String s=LiveModeCommand.normalized(raw).replaceFirst("^(?:hey )?anita +","");
        return s.matches("(?:bana )?(?:son )?(?:promptu|promtu|prompt|bunu|soyledigini|az onceki promptu|onu) (?:bana )?(?:yazi(?:li)? olarak ver|yaziya dok|yaziyla ver|ekranda goster|ekrana ver|goster|kopyalamak istiyorum)(?: misin| musun)?")
            ||s.matches("(?:bana )?(?:yazili olarak ver|yazi olarak ver|yaziya dok|ekranda goster)(?: misin| musun)?");
    }
    void input(String chunk){
        if(inputOverflow||chunk==null||chunk.isEmpty())return;
        input=merge(input,chunk);
        if(input.length()>8192){input="";inputOverflow=true;}
    }
    String inputDone(){
        String result=inputOverflow?"":input.trim();input="";inputOverflow=false;
        requested=request(result);return result;
    }
    void output(String chunk){
        if(outputOverflow||chunk==null||chunk.isEmpty())return;
        output=merge(output,chunk);
        if(output.length()>24000){output="";outputOverflow=true;}
    }
    void done(){complete=true;}
    String take(){
        if(!complete)return null;
        String value=requested&&!outputOverflow?output.trim():"";
        resetTurn();if(value.isEmpty())return null;
        last=value;return value;
    }
    String last(){return last;}
    boolean requested(){return requested;}
    void discard(){resetTurn();}
    void clear(){discard();input="";inputOverflow=false;last="";}
    private void resetTurn(){output="";outputOverflow=false;requested=false;complete=false;}
    private static String merge(String base,String part){
        if(base.isEmpty())return part;
        if(part.startsWith(base))return part;
        if(base.endsWith(part))return base;
        // Preserve provider whitespace and punctuation; complete-word fragments can omit spaces.
        return base+((Character.isWhitespace(base.charAt(base.length()-1))||Character.isWhitespace(part.charAt(0))||part.matches("^[.,!?;:’'\\-].*"))?"":" ")+part;
    }
}