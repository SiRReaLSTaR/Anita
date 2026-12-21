package com.white.anita;
import java.util.Objects;
public final class WakeWordsFixtures {
    static void same(String expected,String heard){
        String actual=WakeWords.command(heard);
        if(!Objects.equals(expected,actual))throw new AssertionError(heard+" => "+actual);
    }
    public static void main(String[] args){
        same("", " Anita ");
        same("", "Anıta.");
        same("", "Hey Anita!");
        same("YouTube’u aç", "ANİTA, YouTube’u aç");
        same("ekran görüntüsü al", "Anita ekran görüntüsü al");
        same("ekranı paylaş", "Anita, ekranı paylaş");
        same(null, "Bence Anita güzel");
        same(null, "Anita'nın sesi");
        same(null, "Anitalar");
        same(null, "Instagram aç");
        same(null, null);
        System.out.println("PASS: standalone and prefixed wake phrases, Turkish spelling, unrelated voices ignored.");
    }
}
