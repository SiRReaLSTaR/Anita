package com.white.anita;

import java.text.Normalizer;
import java.time.*;
import java.util.*;
import java.util.regex.*;

/** Bounded, explicit local commands; never a model-generated tool call. */
final class ReminderCommand {
 enum Kind { ADD, LIST, CANCEL, SETUP, UNCLEAR }
 final Kind kind; final LocalDateTime at; final String title; final int id; final int days;
 private ReminderCommand(Kind kind,LocalDateTime at,String title,int id,int days){this.kind=kind;this.at=at;this.title=title;this.id=id;this.days=days;}
 private static ReminderCommand simple(Kind k){return new ReminderCommand(k,null,"",0,0);}
 private static String fold(String s){return Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace('ı','i'),Normalizer.Form.NFD).replaceAll("\\p{M}","");}
 private static Pattern p(String s){return Pattern.compile(s,Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE);}
 private static final String[] UNITS={"sifir","bir","iki","uc","dort","bes","alti","yedi","sekiz","dokuz"};
 private static final String[] TENS={"","on","yirmi","otuz","kirk","elli"};
 private static final String NUM="(?:\\d{1,4}|(?:on|yirmi|otuz|k[ıi]rk|elli)(?: +(?:bir|iki|[üu][çc]|d[öo]rt|be[şs]|alt[ıi]|yedi|sekiz|dokuz))?|s[ıi]f[ıi]r|bir|iki|[üu][çc]|d[öo]rt|be[şs]|alt[ıi]|yedi|sekiz|dokuz)";
 private static int value(String s){if(s==null)return 0;String f=fold(s.trim());try{return Integer.parseInt(f);}catch(NumberFormatException ignored){}
  for(int i=0;i<UNITS.length;i++)if(f.equals(UNITS[i]))return i;
  for(int i=1;i<TENS.length;i++){if(f.equals(TENS[i]))return i*10;for(int j=1;j<UNITS.length;j++)if(f.equals(TENS[i]+" "+UNITS[j]))return i*10+j;}return -1;
 }
 static ReminderCommand parse(String raw,LocalDateTime now){
  if(raw==null||raw.length()>150||raw.matches(".*[\\p{Cntrl}<>].*"))return null;
  String s=raw.trim().replaceFirst("(?iu)^(?:hey +)?anita[\\s,.:!]+","").replaceFirst("[.!?]+$","").replaceAll(" +"," ").trim();
  String f=fold(s);
  if(f.matches("(?:hatirlatici(?:larim|larimi|lari|lar)?|(?:bugunku|yarinki) hatirlaticilarim)(?: (?:neler|ne|neler var|ne var|var mi|soyle|listele|goster))?|hatirlaticilarimi listele|hatirlaticilari (?:soyle|listele|goster)"))
   return new ReminderCommand(Kind.LIST,null,"",0,f.startsWith("bugunku")?1:f.startsWith("yarinki")?2:0);
  if(f.matches("hatirlatici(?:lar)? (?:ayarlari|izni|izinleri)|hatirlatici(?:lari)? ac"))return simple(Kind.SETUP);
  Matcher cancel=p("^hat[ıi]rlat[ıi]c[ıi](?:y[ıi])? +(?:numara +)?#?(\\d{1,9}) +iptal et$").matcher(s);
  if(cancel.matches()){int id=Integer.parseInt(cancel.group(1));return new ReminderCommand(Kind.CANCEL,null,"",id,0);}
  boolean pref=f.matches("^hatirlatici kur(?:[ ,:].*)?$");
  boolean suffix=f.matches(".*(?:^| )(?:hatirlat|hatirlatmasi yap|hatirlatici kur|beni uyar)$");
  if(!pref&&!suffix)return null;
  if(f.matches(".*\\b(?:diye|sordum|istemiyorum|yapma|kurma|hatirlatma|degil)\\b.*"))return null;
  String body=s;
  if(pref)body=body.replaceFirst("(?iu)^hat[ıi]rlat[ıi]c[ıi] kur[ ,:]*","");
  else body=body.replaceFirst("(?iu)[ ,:]*(?:hat[ıi]rlatmas[ıi] yap|hat[ıi]rlat[ıi]c[ıi] kur|beni uyar|hat[ıi]rlat)$","").trim();
  Matcher relative=p("^("+NUM+") +(dakika|saat) +sonra(?:[ ,:]+(.*))?$").matcher(body);
  LocalDateTime target=null;String title=null;
  if(relative.matches()){
   int amount=value(relative.group(1));boolean hour=fold(relative.group(2)).equals("saat");
   if(amount<1||amount>(hour?720:43200))return simple(Kind.UNCLEAR);
   target=hour?now.plusHours(amount):now.plusMinutes(amount);title=relative.group(3);
  }else{
   Matcher absolute=p("^(bug[üu]n|yar[ıi]n) +(?:(sabah|ak[şs]am|[öo][ğg]leden sonra) +)?saat +("+NUM+")(?:(?:[:.]| +)("+NUM+"))?(?: *['’] *(?:da|de|ta|te))?(?: +(?:da|de|ta|te))?(?:[ ,:]+(.*))?$").matcher(body);
   if(!absolute.matches())return simple(Kind.UNCLEAR);
   int h=value(absolute.group(3)),m=value(absolute.group(4));
   if(absolute.group(2)!=null&&!fold(absolute.group(2)).equals("sabah")&&h<12)h+=12;
   if(h<0||h>23||m<0||m>59)return simple(Kind.UNCLEAR);
   LocalDate day=now.toLocalDate().plusDays(fold(absolute.group(1)).startsWith("yar")?1:0);
   target=day.atTime(h,m);title=absolute.group(5);
  }
  if(!target.isAfter(now))return simple(Kind.UNCLEAR);
  String label=title==null?"":title.trim().replaceFirst("^[ ,:]+","");
  if(label.isEmpty()||fold(label).equals("beni"))label="Hatırlatma";
  if(label.length()>100)return simple(Kind.UNCLEAR);
  return new ReminderCommand(Kind.ADD,target,label,0,0);
 }
 @Override public String toString(){return kind+":"+at+":"+title+":"+id;}
}
