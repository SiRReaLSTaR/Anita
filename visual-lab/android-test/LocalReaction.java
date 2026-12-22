package com.white.anita;
import java.text.Normalizer;
import java.util.Locale;

final class LocalReaction {
 static String reply(String raw) {
  if(raw==null||raw.length()>100)return null;
  String s=Normalizer.normalize(raw.toLowerCase(Locale.ROOT).replace('ı','i'),Normalizer.Form.NFD)
    .replaceAll("\\p{M}","").replaceAll("[^a-z0-9 ]"," ").trim().replaceAll(" +"," ")
    .replaceFirst("^anita +","").replaceFirst(" +(?:ortak|anita)$","");
  if(s.matches("aynen|tamam|tamamdir|oldu|onayliyorum|onayladim|dogru|evet"))return "Tamamdır.";
  if(s.matches("(?:cok )?(?:begendim|guzel|harika|mukemmel|super)|bayildim|eline saglik|aferin|tesekkurler|hosuma gitti"))return "Beğenmene sevindim.";
  if(s.matches("begenmedim|begenmiyorum|olmadi|olmamis|guzel degil|hosuma gitmedi|sevmedim"))return "Anladım. Neyi değiştirmemi istersin?";
  return null;
 }
}
