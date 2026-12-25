package com.white.anita;

import java.text.Normalizer;
import java.util.Locale;

enum ScreenCommand {
    SHOT, SHARE, LOOK, TRANSLATE,
    /** The pencil's boxed part. Started by touch only; parse() never returns it. */
    PEN;
    /** One screen image that stays in memory, goes to Gemini and is never saved. */
    boolean inMemory(){return this==LOOK||this==TRANSLATE||this==PEN;}
    static ScreenCommand parse(String raw){
        if(raw==null||raw.length()>100)return null;
        String s=Normalizer.normalize(raw.toLowerCase(Locale.ROOT).replace('ı','i'),Normalizer.Form.NFD)
            .replaceAll("\\p{M}","").replaceAll("[^a-z0-9 ]+"," ").trim().replaceAll(" +"," ")
            .replaceFirst("^(?:hey )?anita +","").replaceFirst("^(?:lutfen|simdi) +","")
            .replaceFirst(" +lutfen$","");
        if(s.matches("(?:son )?(?:ekrani|ekran|ekran goruntusu(?:nu)?|son goruntuyu|goruntuyu) (?:paylas|paylasir misin|paylasabilir misin)"))
            return SHARE;
        if(s.matches("(?:ekran goruntusu|ekranin goruntusunu|ekran goruntusunu|ekran resmi|ekran fotosu|screenshot|ss) (?:al|cek|kaydet|alir misin|alabilir misin|ceker misin|cekebilir misin)"))
            return SHOT;
        if(s.matches("(?:ekrana|ekranima) (?:bak|bakar misin|bakabilir misin)|(?:ekranda|ekranimda) (?:ne|neler) var|(?:ekrani|ekranimi) (?:oku|yorumla|incele|anlat)"))
            return LOOK;
        if(s.matches("(?:(?:ekrandaki|ekranimdaki) (?:yaziyi|yazilari|metni|metinleri)|ekrani|ekranimi) turkce ?ye (?:cevir|cevirir misin|cevirebilir misin)"))
            return TRANSLATE;
        return null;
    }
}
