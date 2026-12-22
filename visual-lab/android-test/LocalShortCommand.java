package com.white.anita;

import java.text.Normalizer;
import java.util.Locale;

/** Strict experimental phoneme-only allowlist; never recognizes a word inside a longer sentence. */
final class LocalShortCommand {
    static String phones(String raw){
        if(raw==null||raw.length()>180)return "";
        return Normalizer.normalize(raw.toLowerCase(Locale.ROOT),Normalizer.Form.NFD)
          .replaceAll("\\p{M}","").replace("ˈ","").replace("ˌ","").replace("ː","").replace("ˑ","")
          .replace('ɑ','a').replace('ɐ','a').replace('ɾ','r').replace('ɹ','r').replace('ɪ','i')
          .replace('ɡ','g').replace('ɯ','ı').replace('ʃ','ş').replace('ʒ','j')
          .replace("tş","ç").replace("d j","dj").replace('ʧ','ç').replace('ʤ','c')
          .replace('ʰ',' ').replaceAll("\\s+","");
    }
    static String match(String raw){
        String p=phones(raw);
        if(p.startsWith("anita"))p=p.substring(5);
        if(p.equals("karart")||p.equals("ekranıkarart"))return "karart";
        if(p.equals("parlat")||p.equals("ekranıparlat"))return "parlat";
        if(p.equals("sesifulle")||p.equals("sesifule"))return "sesi fulle";
        if(p.equals("sesikıs"))return "sesi kıs";
        if(p.equals("şarj")||p.equals("şarjkaç"))return "şarj";
        if(p.matches("(?:jutub|jutup|yutub|youtube)(?:(?:u|ı|i)?aç)?"))return "YouTube aç";
        if(p.matches("(?:instagram|instigram)(?:(?:ı|i)?aç)?"))return "Instagram aç";
        if(p.matches("(?:tiktok|tiktak)(?:(?:u|ı)?aç)?"))return "TikTok aç";
        if(p.matches("(?:vatsap|watsap|whatsapp)(?:(?:ı|i)?aç)?"))return "WhatsApp aç";
        if(p.matches("opera(?:(?:yı|yi|jı|ji)?aç)?"))return "Opera aç";
        if(p.matches("(?:plejstor|pleystor|playstore)(?:(?:u|ı)?aç)?"))return "Play Store aç";
        if(p.matches("(?:gemini|ceminaj|geminaj)(?:(?:ji|yi)?aç)?"))return "Gemini aç";
        return null;
    }
    static String normalizedIntent(String raw){
        if(raw==null)return null;
        String value=LiveModeCommand.stopOrCommand(raw);
        VoiceCommand bare=value==null?LiveModeCommand.bareApp(raw):null;
        if(value==null&&bare==null||value!=null&&value.isEmpty())return null;
        SystemCommand sys=SystemCommand.parse(value);
        if(sys!=null){
            if(sys.kind==SystemCommand.Kind.BRIGHT_SET&&sys.percent==20)return "karart";
            if(sys.kind==SystemCommand.Kind.BRIGHT_SET&&sys.percent==100)return "parlat";
            if(sys.kind==SystemCommand.Kind.VOLUME_SET&&sys.percent==20)return "sesi kıs";
            if(sys.kind==SystemCommand.Kind.VOLUME_SET&&sys.percent==100)return "sesi fulle";
            if(sys.kind==SystemCommand.Kind.BATTERY)return "şarj";
            return null;
        }
        VoiceCommand app=bare!=null?bare:VoiceCommand.parse(value);
        if(app==null||(app.kind!=VoiceCommand.Kind.OPEN&&app.kind!=VoiceCommand.Kind.NAME))return null;
        for(String key:AppNames.keys(app.text,true)){
           switch(AppNames.canonical(key)){
              case "youtube":return "YouTube aç";
              case "instagram":return "Instagram aç";
              case "tiktok":return "TikTok aç";
              case "whatsapp":return "WhatsApp aç";
              case "opera":return "Opera aç";
              case "playstore":return "Play Store aç";
              case "gemini":return "Gemini aç";
           }
        }
        return null;
    }
}