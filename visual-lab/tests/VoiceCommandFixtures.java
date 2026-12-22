package com.white.anita;
public final class VoiceCommandFixtures {
    static void check(boolean x){if(!x)throw new AssertionError();}
    static void open(String user,String key){
        VoiceCommand c=VoiceCommand.parse(user);
        check(c!=null&&c.kind==VoiceCommand.Kind.OPEN);
        check(AppNames.keys(c.text,true).stream().map(AppNames::canonical).anyMatch(key::equals));
    }
    static void search(String user,String query){
        VoiceCommand c=VoiceCommand.parse(user);
        check(c!=null&&c.kind==VoiceCommand.Kind.YOUTUBE_SEARCH);
        if(!query.equals(c.text))throw new AssertionError(c.text);
    }
    public static void main(String[] args){
        open("YouTube’u aç.", "youtube");
        open("Anita, Instagram’ı açar mısın?", "instagram");
        open("Tik Tok'u aç", "tiktok");
        open("Aç Chrome’u", "chrome");
        open("WhatsApp uygulamasını aç", "whatsapp");
        open("TikTok Lite'ı aç", "tiktoklite");
        open("takvimi aç","takvim");
        search("YouTube’da Galatasaray’ın maç özetini bul.", "Galatasaray'ın maç özetini");
        search("Anita YouTube da Türkçe yapay zekâ ara lütfen", "Türkçe yapay zekâ");
        search("YouTube'da A&B #1 ara", "A&B #1");
        check(VoiceCommand.parse("YouTube nedir?")==null);
        check(VoiceCommand.parse("YouTube'u açma").kind!=VoiceCommand.Kind.OPEN);
        check(VoiceCommand.parse("https://example.com aç")==null);
        check(VoiceCommand.parse("Instagram’da birini ara").kind==VoiceCommand.Kind.NAME);
        check(VoiceCommand.parse("Göz kırp").kind==VoiceCommand.Kind.NAME);
        check(!AppNames.keys("Göz kırp",false).contains("youtube"));
        check(VoiceCommand.parse("Opera").kind==VoiceCommand.Kind.NAME);
        check(VoiceCommand.parse("Ceminay Ceminay").kind==VoiceCommand.Kind.NAME);
        check(AppNames.keys("Ceminay Ceminay",false).stream().map(AppNames::canonical).anyMatch("gemini"::equals));
        open("Ceminay'ı aç", "gemini");
        open("Cemini aç", "gemini");
        open("Operayı aç", "opera");
        open("Opera’yı aç", "opera");
        open("Opera yı aç", "opera");
        open("Opera Mini'yi aç", "operamini");
        open("YouTube yu aç", "youtube");
        open("Youtubeu aç", "youtube");
        open("Yutubu aç", "youtube");
        open("Tik toku aç", "tiktok");
        open("TikTok’u aç", "tiktok");
        open("TikTok u aç", "tiktok");
        System.out.println("PASS: local Turkish app commands, quoted brand aliases, Unicode search text, noncommands.");
    }
}
