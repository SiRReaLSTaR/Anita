package com.white.anita;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.*;

final class SystemCommand {
    enum Kind { HOME, BACK, RECENTS, NOTIFICATIONS, DISMISS_NOTIFICATIONS, QUICK_SETTINGS, LOCK,
        VOLUME_UP, VOLUME_DOWN, VOLUME_SET, VOLUME_MUTE, VOLUME_RESTORE,
        BRIGHT_UP, BRIGHT_DOWN, BRIGHT_SET, BRIGHT_AUTO, BRIGHT_PERMISSION,
        WIFI_SETTINGS, BLUETOOTH_SETTINGS, BATTERY, STORAGE, INVALID_PERCENT }
    final Kind kind;
    final int percent;
    private SystemCommand(Kind kind,int percent){this.kind=kind;this.percent=percent;}
    private static SystemCommand command(Kind k){return new SystemCommand(k,-1);}
    private static final Pattern LEVEL=Pattern.compile("^(ses(?:i| seviyesini)?|medya sesi(?:ni)?|parlaklik|parlakligi|ekran parlakligini) (?:yuzde )?([a-z0-9 ]{1,30})(?: yuzde)? (?:yap|ayarla|getir|cikar|indir)$");
    private static final String[] ONES={"sifir","bir","iki","uc","dort","bes","alti","yedi","sekiz","dokuz"};
    private static final String[] TENS={"","on","yirmi","otuz","kirk","elli","altmis","yetmis","seksen","doksan"};
    static int percentage(String s){
        s=s.trim().replaceFirst("^(?:yuzde) +","").replaceFirst(" +yuzde$","");
        if(s.matches("[0-9]{1,7}")){int n=Integer.parseInt(s);return n<=100?n:-1;}
        if(s.equals("yuz")||s.equals("bir yuz")||s.equals("yuzde yuz"))return 100;
        for(int i=0;i<ONES.length;i++)if(s.equals(ONES[i]))return i;
        for(int i=1;i<TENS.length;i++){if(s.equals(TENS[i]))return i*10;for(int j=1;j<ONES.length;j++)if(s.equals(TENS[i]+" "+ONES[j]))return i*10+j;}
        return -1;
    }
    static SystemCommand parse(String raw){
        if(raw==null||raw.length()>120)return null;
        // Reject negation and multiple commands by exact, full-utterance matching.
        String s=Normalizer.normalize(raw.toLowerCase(Locale.ROOT).replace('ı','i'),Normalizer.Form.NFD)
            .replaceAll("\\p{M}","").replace("%"," yuzde ").replaceAll("[^a-z0-9 ]+"," ").trim().replaceAll(" +"," ")
            .replaceFirst("^(?:hey )?anita +","").replaceFirst("^(?:lutfen|simdi) +","").replaceFirst(" +lutfen$","");
        if(s.matches("ana ekrana (?:don|git|cik)|ana ekrani ac|eve don"))return command(Kind.HOME);
        if(s.matches("(?:bir )?geri (?:git|don|gel)|geri tusuna bas"))return command(Kind.BACK);
        if(s.matches("(?:(?:son|acik|son kullanilan) uygulamalari|son uygulamalar) (?:goster|ac)|coklu gorev ekranini ac"))return command(Kind.RECENTS);
        if(s.matches("bildirim(?:leri| panelini| ekranini) (?:ac|goster|indir)"))return command(Kind.NOTIFICATIONS);
        if(s.matches("bildirim(?:leri| panelini| ekranini) (?:kapat|gizle|yukari kaldir)"))return command(Kind.DISMISS_NOTIFICATIONS);
        if(s.matches("hizli ayarlari (?:ac|goster)|kontrol merkezini ac"))return command(Kind.QUICK_SETTINGS);
        if(s.matches("ekrani kilitle|tableti kilitle|ekrani kapat"))return command(Kind.LOCK);
        if(s.matches("(?:sesi|medya sesini|ses seviyesini) (?:artir|arttir|yukselt|ac biraz|biraz ac)"))return command(Kind.VOLUME_UP);
        if(s.matches("(?:sesi|medya sesini|ses seviyesini) (?:azalt|kis|dusur|biraz kis)"))return command(Kind.VOLUME_DOWN);
        if(s.matches("(?:sesi|medya sesini) (?:kapat|sustur)|sessize al"))return command(Kind.VOLUME_MUTE);
        if(s.matches("(?:sesi|medya sesini) (?:ac|geri ac)|sesi geri getir"))return command(Kind.VOLUME_RESTORE);
        if(s.matches("(?:parlakligi|ekran parlakligini) (?:artir|arttir|yukselt)|ekrani parlat"))return command(Kind.BRIGHT_UP);
        if(s.matches("(?:parlakligi|ekran parlakligini) (?:azalt|dusur|kis)|ekrani karart"))return command(Kind.BRIGHT_DOWN);
        if(s.matches("otomatik parlakligi ac|parlakligi otomatik yap"))return command(Kind.BRIGHT_AUTO);
        if(s.matches("parlaklik iznini ac|parlaklik izni ver|parlaklik ayarlarina git"))return command(Kind.BRIGHT_PERMISSION);
        Matcher m=LEVEL.matcher(s);
        if(m.matches()){
            int value=percentage(m.group(2));
            Kind k=m.group(1).contains("ses")?Kind.VOLUME_SET:Kind.BRIGHT_SET;
            return value<0?command(Kind.INVALID_PERCENT):new SystemCommand(k,value);
        }
        if(s.matches("(?:wi fi|wifi|kablosuz ag|internet) ayarlarini (?:ac|goster)"))return command(Kind.WIFI_SETTINGS);
        if(s.matches("bluetooth ayarlarini (?:ac|goster)"))return command(Kind.BLUETOOTH_SETTINGS);
        if(s.matches("(?:sarjim|pilim|sarj|pil) yuzde kac|(?:sarj|pil) durumunu (?:soyle|goster)|ne kadar sarjim var"))return command(Kind.BATTERY);
        if(s.matches("ne kadar bos (?:alanim|depolama alanim) var|bos depolama alanini (?:soyle|goster)|hafizamda ne kadar yer var"))return command(Kind.STORAGE);
        return null;
    }
}
