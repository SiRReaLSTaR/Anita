package com.white.anita;

import java.text.Normalizer;
import java.util.Locale;

/** A deliberately bounded local handoff. No model tool call can perform a device action. */
final class LiveModeCommand {
    static String normalized(String raw) {
        return raw==null?"":Normalizer.normalize(raw.toLowerCase(Locale.ROOT).replace('ı','i'),Normalizer.Form.NFD)
            .replaceAll("\\p{M}","").replaceAll("[^a-z0-9 ]+"," ").trim().replaceAll(" +"," ");
    }
    static boolean start(String raw) {
        String s=normalized(raw).replaceFirst("^(?:hey )?anita +","");
        return s.matches("(?:(?:gemini|geminay|cemini|ceminay|cemina|gemina) )?(?:live|layv|layf)(?: ?i| ?yi)? (?:ac|baslat)|(?:canli|dogal) (?:sesli )?(?:sohbeti|sohbet modunu|modu) (?:ac|baslat)|(?:canli|dogal) (?:sesli )?(?:sohbete|sohbet moduna|moda) gec|canli mod");
    }
    static String stopOrCommand(String raw) {
        if(raw==null||raw.length()>150||raw.trim().endsWith("?"))return null;
        String n=normalized(raw);
        if(!n.matches("^(?:hey )?anita .+"))return null;
        String s=n.replaceFirst("^(?:hey )?anita +","");
        if(s.matches("(?:(?:gemini|geminay|cemini|ceminay|cemina|gemina) )?(?:live|layv|layf)(?: ?i| ?yi)? (?:kapat|durdur|bitir)|(?:yerel )?komut moduna (?:gec|don)|(?:canli (?:sesli )?)?(?:sohbeti|sohbet modunu|modu) (?:kapat|bitir|durdur)"))return "";
        // Explicit addressing distinguishes a command from a general conversation.
        String user=raw.trim().replaceFirst("(?iu)^(?:hey +)?anita[ ,:]+","").replaceFirst("(?iu)^komut[ ,:]+","");
        if(user.equals(raw.trim()))return null;
        SystemCommand device=SystemCommand.parse(user);
        if(device!=null&&device.kind!=SystemCommand.Kind.INVALID_PERCENT&&device.kind!=SystemCommand.Kind.LOCK&&device.kind!=SystemCommand.Kind.BRIGHT_PERMISSION)return user;
        if(ScreenCommand.parse(user)!=null)return user;
        VoiceCommand app=VoiceCommand.parse(user);
        if(app!=null&&(app.kind==VoiceCommand.Kind.OPEN||app.kind==VoiceCommand.Kind.YOUTUBE_SEARCH))return user;
        return null;
    }
}
