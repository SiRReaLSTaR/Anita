package com.white.anita;
public final class ScreenCommandFixtures {
    static void same(ScreenCommand expected,String text){
        ScreenCommand actual=ScreenCommand.parse(text);
        if(actual!=expected)throw new AssertionError(text+": "+actual);
    }
    public static void main(String[] args){
        same(ScreenCommand.DOWN,"Ekranı indir");
        same(ScreenCommand.DOWN,"Sayfayı biraz aşağı kaydır.");
        same(ScreenCommand.UP,"Sayfayı yukarı kaydır");
        same(ScreenCommand.TOP,"Yukarı çık");
        same(ScreenCommand.TOP,"En üste çık");
        same(ScreenCommand.TOP,"Anita, sayfanın en üstüne çık.");
        same(ScreenCommand.BOTTOM,"En alta in.");
        same(ScreenCommand.BOTTOM,"Sayfanın en altına git.");
        same(ScreenCommand.SHOT,"Ekran görüntüsü al.");
        same(ScreenCommand.SHOT,"Ekranın görüntüsünü çek.");
        same(ScreenCommand.SHARE,"Ekran görüntüsü paylaş.");
        same(ScreenCommand.SHARE,"Ekranı paylaş.");
        same(ScreenCommand.SHARE,"Son ekran görüntüsünü paylaş.");
        same(null,"Ekran görüntüsünü paylaşma.");
        same(null,"Ekran görüntüsü alma.");
        same(null,"Ekran görüntüsü nasıl alınır?");
        same(null,"YouTube'u aç.");
        same(null,"Galatasaray maç özeti");
        if(ScreenCommand.TOP.boundary(-1,400)||ScreenCommand.TOP.boundary(0,0)
          ||!ScreenCommand.TOP.boundary(1,555)||!ScreenCommand.BOTTOM.boundary(554,555)
          ||ScreenCommand.BOTTOM.boundary(400,555)||ScreenCommand.DOWN.boundary(555,555)
          ||ScreenCommand.MAX_SWIPE>16)throw new AssertionError("scroll bounds");
        System.out.println("PASS: explicit Turkish screen commands, negative commands, scroll edge and bound.");
    }
}
