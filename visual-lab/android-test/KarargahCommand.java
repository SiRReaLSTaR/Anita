package com.white.anita;

import java.text.Normalizer;
import java.util.Locale;

/** Explicit UI-only destination, never a model-generated tool or app name. */
final class KarargahCommand {
 static boolean open(String raw){
  if(raw==null||raw.length()>100||raw.trim().endsWith("?"))return false;
  String s=Normalizer.normalize(raw.toLowerCase(Locale.ROOT).replace('ı','i'),Normalizer.Form.NFD)
   .replaceAll("\\p{M}","").replaceAll("[^a-z0-9 ]+"," ").trim().replaceAll(" +"," ")
   .replaceFirst("^(?:hey )?anita +","");
  return s.matches("karargah(?:i)?(?: ac)?|karargah modu(?:nu ac|na gec)?|komuta merkezi(?:ni ac)?");
 }
}
