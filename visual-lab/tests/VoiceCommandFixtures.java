package com.white.anita;
public final class VoiceCommandFixtures {
    static void check(boolean x){if(!x)throw new AssertionError();}
    static void open(String user,String key){
        VoiceCommand c=VoiceCommand.parse(user);
        check(c!=null&&c.kind==VoiceCommand.Kind.OPEN);
        String k=VoiceCommand.appKey(c.text);
        check(k.equals(key)||VoiceCommand.baseKey(c.text).equals(key));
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
        check(VoiceCommand.parse("YouTube'u açma")==null);
        check(VoiceCommand.parse("https://example.com aç")==null);
        check(VoiceCommand.parse("Instagram’da birini ara")==null);
        check(VoiceCommand.parse("Göz kırp")==null);
        System.out.println("PASS: local Turkish app commands, quoted brand aliases, Unicode search text, noncommands.");
    }
}
