package com.white.anita;

import java.text.Normalizer;
import java.util.Locale;

enum ScreenCommand {
    DOWN,UP,BOTTOM,TOP,SHOT,SHARE;
    static ScreenCommand parse(String raw){
        if(raw==null||raw.length()>100)return null;
        String s=Normalizer.normalize(raw.toLowerCase(Locale.ROOT).replace('ı','i'),Normalizer.Form.NFD)
            .replaceAll("\\p{M}","").replaceAll("[^a-z0-9 ]+"," ").trim().replaceAll(" +"," ")
            .replaceFirst("^(?:hey )?anita +","").replaceFirst("^(?:lutfen|simdi) +","")
            .replaceFirst(" +lutfen$","");
        if(s.matches("(?:son )?(?:ekrani|ekran|ekran goruntusu(?:nu)?|son goruntuyu|goruntuyu) (?:paylas|paylasir misin)"))return SHARE;
        if(s.matches("(?:ekran goruntusu|ekranin goruntusunu|ekran goruntusunu|ekran resmi|ekran fotosu|screenshot|ss) (?:al|cek|kaydet)"))
            return SHOT;
        if(s.matches("(?:(?:ekrani|sayfayi|sayfanin) )?(?:en (?:ust|bas)(?:a|e|ina|une)?|basa|tepeye) (?:cik|git|kaydir|don|gotur)"))
            return TOP;
        if(s.matches("(?:(?:ekrani|sayfayi|sayfanin) )?(?:en alt(?:a|ina)?|sayfa sonuna|sona) (?:in|git|kaydir|indir|gotur)"))
            return BOTTOM;
        if(s.matches("(?:(?:ekrani|sayfayi) )?(?:biraz )?asagi(?:ya)? (?:kaydir|in|indir|git)")||
            s.matches("(?:ekrani|sayfayi) indir"))return DOWN;
        if(s.matches("(?:(?:ekrani|sayfayi) )?(?:biraz )?yukari(?:ya)? (?:kaydir|cik|git|cikar)"))
            return s.matches("yukari(?:ya)? cik")?TOP:UP;
        return null;
    }
    boolean longMove(){return this==TOP||this==BOTTOM;}
    boolean down(){return this==BOTTOM||this==DOWN;}
    boolean boundary(int y,int max){
        return longMove()&&max>0&&y>=0&&(down()?y>=max-2:y<=2);
    }
    static final int MAX_SWIPE=16;
}
