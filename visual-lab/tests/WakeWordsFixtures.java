package com.white.anita;
public final class WakeWordsFixtures {
    static void same(boolean expected,String heard){
        if(WakeWords.heard(heard)!=expected)throw new AssertionError(String.valueOf(heard));
    }
    public static void main(String[] args){
        same(true, " Anita ");
        same(true, "Anıta.");
        same(true, "Hey Anita!");
        same(false, "ANİTA, YouTube’u aç");
        same(false, "Anita ekran görüntüsü al");
        same(false, "Bence Anita güzel");
        same(false, "Anita'nın sesi");
        same(false, "Anitalar");
        same(false, "Instagram aç");
        same(false, null);
        System.out.println("PASS: only standalone Anita wakes; background phrases cannot run commands.");
    }
}
