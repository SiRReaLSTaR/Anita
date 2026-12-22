package com.white.anita;
public final class SystemCommandFixtures {
    private static int count;
    static void expect(String s,SystemCommand.Kind kind,int value){
        SystemCommand c=SystemCommand.parse(s);
        if(c==null||c.kind!=kind||c.percent!=value)throw new AssertionError(s+" -> "+(c==null?"null":c.kind+" "+c.percent));
        count++;
    }
    static void no(String s){if(SystemCommand.parse(s)!=null)throw new AssertionError("Unexpected system command: "+s);count++;}
    public static void main(String[] args){
        expect("Anita, ana ekrana dön.",SystemCommand.Kind.HOME,-1);
        expect("Geri git",SystemCommand.Kind.BACK,-1);
        expect("Son kullanılan uygulamaları göster",SystemCommand.Kind.RECENTS,-1);
        expect("Bildirim panelini aç",SystemCommand.Kind.NOTIFICATIONS,-1);
        expect("Bildirim panelini kapat",SystemCommand.Kind.DISMISS_NOTIFICATIONS,-1);
        expect("Hızlı ayarları aç",SystemCommand.Kind.QUICK_SETTINGS,-1);
        expect("Ekranı kilitle",SystemCommand.Kind.LOCK,-1);
        expect("Sesi artır",SystemCommand.Kind.VOLUME_UP,-1);
        expect("Anita sesi azalt",SystemCommand.Kind.VOLUME_DOWN,-1);
        expect("Sesi yüzde elli yap",SystemCommand.Kind.VOLUME_SET,50);
        expect("Sesi %75 yap",SystemCommand.Kind.VOLUME_SET,75);
        expect("Medya sesini yüzde otuz iki yap",SystemCommand.Kind.VOLUME_SET,32);
        expect("Sesi kapat",SystemCommand.Kind.VOLUME_MUTE,-1);
        expect("Sesi aç",SystemCommand.Kind.VOLUME_RESTORE,-1);
        expect("Parlaklığı artır",SystemCommand.Kind.BRIGHT_UP,-1);
        expect("Ekranı karart",SystemCommand.Kind.BRIGHT_SET,20);
        expect("Karart",SystemCommand.Kind.BRIGHT_SET,20);
        expect("Anita karart?",SystemCommand.Kind.BRIGHT_SET,20);
        expect("Ekranı parlat",SystemCommand.Kind.BRIGHT_SET,100);
        expect("Parlat",SystemCommand.Kind.BRIGHT_SET,100);
        expect("Anita parlat?",SystemCommand.Kind.BRIGHT_SET,100);
        expect("Ekranı biraz karart",SystemCommand.Kind.BRIGHT_DOWN,-1);
        expect("Ekranı biraz parlat",SystemCommand.Kind.BRIGHT_UP,-1);
        expect("Parlaklığı yüzde yetmiş yap",SystemCommand.Kind.BRIGHT_SET,70);
        expect("Ekran parlaklığını %100 ayarla",SystemCommand.Kind.BRIGHT_SET,100);
        expect("Ekran parlaklığını yüzde doksan dokuz yap",SystemCommand.Kind.BRIGHT_SET,99);
        expect("Sesi yüzde yüz yap",SystemCommand.Kind.VOLUME_SET,100);
        expect("Sesi %150 yap",SystemCommand.Kind.INVALID_PERCENT,-1);
        expect("Otomatik parlaklığı aç",SystemCommand.Kind.BRIGHT_AUTO,-1);
        expect("Parlaklık izni ver",SystemCommand.Kind.BRIGHT_PERMISSION,-1);
        expect("Wi-Fi ayarlarını aç",SystemCommand.Kind.WIFI_SETTINGS,-1);
        expect("Bluetooth ayarlarını aç",SystemCommand.Kind.BLUETOOTH_SETTINGS,-1);
        expect("Şarjım yüzde kaç?",SystemCommand.Kind.BATTERY,-1);
        expect("Şarj",SystemCommand.Kind.BATTERY,-1);
        expect("Şarj kaç?",SystemCommand.Kind.BATTERY,-1);
        expect("Şarjım kaç?",SystemCommand.Kind.BATTERY,-1);
        expect("Anita şarj",SystemCommand.Kind.BATTERY,-1);
        expect("Ne kadar boş depolama alanım var?",SystemCommand.Kind.STORAGE,-1);
        expect("Anita ekran parlaklığını yüzde yirmi yap",SystemCommand.Kind.BRIGHT_SET,20);
        expect("Ekranın parlaklığını yüzde yirmiye düşür",SystemCommand.Kind.BRIGHT_SET,20);
        expect("Ekran parlaklığı yüzde 20'ye ayarla",SystemCommand.Kind.BRIGHT_SET,20);
        expect("Ekranı biraz karartır mısın?",SystemCommand.Kind.BRIGHT_DOWN,-1);
        expect("Sesi yüzde elliye ayarlar mısın?",SystemCommand.Kind.VOLUME_SET,50);
        expect("Sesi fulle",SystemCommand.Kind.VOLUME_SET,100);
        expect("Anita sesi fulle?",SystemCommand.Kind.VOLUME_SET,100);
        expect("Sesi kıs",SystemCommand.Kind.VOLUME_SET,20);
        expect("Anita sesi kıs?",SystemCommand.Kind.VOLUME_SET,20);
        expect("Sesi biraz kıs",SystemCommand.Kind.VOLUME_DOWN,-1);
        expect("Lütfen ekran parlaklığını yüzde 30 yap",SystemCommand.Kind.BRIGHT_SET,30);
        expect("Sesi sonuna kadar aç",SystemCommand.Kind.VOLUME_SET,100);
        expect("Ekran parlaklığını %20",SystemCommand.Kind.BRIGHT_SET,20);
        expect("Anita ekranı %100 parlat",SystemCommand.Kind.BRIGHT_SET,100);
        for(String s:new String[]{"YouTube'u aç","Anita Instagram'ı aç","Ekran resmi al","Ekranı paylaş",
          "Sesi artırma","Sesi kapatma","Ekranı kilitleme","Ekranı kilitle ve geri dön","sesi yüzde elli yapma",
          "Anita sana ses seviyesini anlatayım","ekranı kaydır","Anita","ekran görüntüsü al","parlaklığı niye azaltıyorsun","WhatsApp'ı aç"})
            no(s);
        System.out.println(count+" system command cases passed");
    }
}
