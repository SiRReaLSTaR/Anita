package com.white.anita;
public final class VoiceCommandFixtures {
    static void check(boolean x){if(!x)throw new AssertionError();}
    static void open(String user,String key){
        VoiceCommand c=VoiceCommand.parse(user);
        check(c!=null&&c.kind==VoiceCommand.Kind.OPEN);
        check(AppNames.keys(c.text,true).stream().map(AppNames::canonical).anyMatch(key::equals));
    }
    static void search(String user,String query){search(user,"youtube",query);}
    static void search(String user,String app,String query){
        VoiceCommand c=VoiceCommand.parse(user);
        if(c==null||c.kind!=VoiceCommand.Kind.APP_SEARCH||!app.equals(c.app)||!query.equals(c.text))
            throw new AssertionError(user+" -> "+(c==null?null:c.kind+" "+c.app+" "+c.text));
    }
    static void noSearch(String user){VoiceCommand c=VoiceCommand.parse(user);if(c!=null&&c.kind==VoiceCommand.Kind.APP_SEARCH)throw new AssertionError(user+" -> "+c.text);}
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
        search("Instagram’da birini ara","instagram","birini");
        search("YouTube'da Tarkan'ı ara","Tarkan");
        search("Spotify Tarkan aç","spotify","Tarkan");
        search("Anita, Spotify'da Sezen Aksu'yu aç","spotify","Sezen Aksu");
        search("TikTok'ta kedi videoları göster","tiktok","kedi videoları");
        search("Tik Tok da yemek tarifi arar mısın?","tiktok","yemek tarifi");
        search("Yutub Tarkan aç","Tarkan");
        search("Spotifay'da Tarkan bul","spotify","Tarkan");
        search("Instagram uygulamasında Tarkan ara","instagram","Tarkan");
        open("YouTube Music aç","youtubemusic");
        // No verb, no search; opening by name stays as before.
        for(String s:new String[]{"YouTube Tarkan","YouTube'da Tarkan","Spotify pahalı oldu","YouTube","Spotify","Instagram hakkında konuşalım",
            "Spotify aç","Instagram'ı aç","Instagram ı aç","TikTok u aç","YouTube yu aç","YouTube da aç","YouTube'u da aç","YouTube uygulamasını aç","Spotify bir aç","YouTube'u açma","YouTube'da ara"})noSearch(s);
        open("Spotify aç","spotify");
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
        check(VoiceCommand.searchTry("tiktok kedi")==0);VoiceCommand.triedSearch(0,3);
        check(VoiceCommand.searchTry("tiktok kedi")==1);VoiceCommand.triedSearch(2,3);
        check(VoiceCommand.searchTry("tiktok kedi")==0);VoiceCommand.triedSearch(1,3);
        check(VoiceCommand.searchTry("instagram kedi")==0);
        System.out.println("PASS: local Turkish app commands, quoted brand aliases, Unicode search text, noncommands.");
    }
}
