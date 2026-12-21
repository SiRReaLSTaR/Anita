package com.white.anita;
public final class ScreenCommandFixtures {
    static void same(ScreenCommand expected,String text){
        ScreenCommand actual=ScreenCommand.parse(text);
        if(actual!=expected)throw new AssertionError(text+": "+actual);
    }
    public static void main(String[] args){
        same(ScreenCommand.SHOT,"Ekran görüntüsü al.");
        same(ScreenCommand.SHOT,"Ekranın görüntüsünü çek.");
        same(ScreenCommand.SHARE,"Ekran görüntüsü paylaş.");
        same(ScreenCommand.SHARE,"Ekranı paylaş.");
        same(ScreenCommand.SHARE,"Son ekran görüntüsünü paylaş.");
        same(null,"Ekran görüntüsünü paylaşma.");
        same(null,"Ekran görüntüsü alma.");
        same(null,"Ekran görüntüsü nasıl alınır?");
        same(null,"Ekranı indir");
        same(null,"Sayfayı biraz aşağı kaydır.");
        same(null,"Sayfayı yukarı kaydır");
        same(null,"En üste çık");
        same(null,"En alta in.");
        System.out.println("PASS: capture and share retained; all scroll commands removed.");
    }
}
