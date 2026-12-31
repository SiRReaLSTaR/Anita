package com.white.anita;
import java.time.*;
public final class ReminderCommandFixtures {
 static int n;
 static final LocalDateTime NOW=LocalDateTime.of(2026,12,31,13,25,47);
 static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);n++;}
 static void add(String raw,LocalDateTime at,String title){ReminderCommand c=ReminderCommand.parse(raw,NOW);check(c!=null&&c.kind==ReminderCommand.Kind.ADD&&at.equals(c.at)&&title.equals(c.title),raw+" -> "+c);}
 static void kind(String raw,ReminderCommand.Kind kind){ReminderCommand c=ReminderCommand.parse(raw,NOW);check(c!=null&&c.kind==kind,raw);}
 static void ignore(String raw){check(ReminderCommand.parse(raw,NOW)==null,"false trigger: "+raw);}
 public static void main(String[] args){
  add("Anita, 5 dakika sonra beni uyar",NOW.plusMinutes(5),"Hatırlatma");
  add("Beş dakika sonra test hatırlatması yap",NOW.plusMinutes(5),"test");
  add("Yarın saat 10:00’da Dilan'ı aramamı hatırlat",LocalDateTime.of(2027,1,1,10,0),"Dilan'ı aramamı");
  add("Bugün saat 13.31’de test hatırlatması yap",LocalDateTime.of(2026,12,31,13,31),"test");
  add("Yarın saat on Dilan'ı aramamı hatırlat",LocalDateTime.of(2027,1,1,10,0),"Dilan'ı aramamı");
  add("2 saat sonra su içmeyi hatırlat",NOW.plusHours(2),"su içmeyi");
  add("Hatırlatıcı kur, 10 dakika sonra egzersiz",NOW.plusMinutes(10),"egzersiz");
  kind("Hatırlatıcılarımı söyle",ReminderCommand.Kind.LIST);
  kind("Bugünkü hatırlatıcılarım neler?",ReminderCommand.Kind.LIST);
  kind("Hatırlatıcı ayarları",ReminderCommand.Kind.SETUP);
  check(ReminderCommand.parse("Hatırlatıcı 2 iptal et",NOW).id==2,"cancel id");
  kind("Saat 10 test hatırlat",ReminderCommand.Kind.UNCLEAR);
  kind("Bugün saat 12 test hatırlat",ReminderCommand.Kind.UNCLEAR);
  kind("Yarın saat 25 test hatırlat",ReminderCommand.Kind.UNCLEAR);
  kind("0 dakika sonra beni uyar",ReminderCommand.Kind.UNCLEAR);
  ignore("Hatırlatıcı nasıl çalışıyor?");
  ignore("Dün söyledim hatırlatıcı kur diye");
  ignore("Bugün saat 16 test hatırlatma");
  ignore("Anita, Google Haritalar");
  ignore("Takvime ekle yarın saat 15 dişçi");
  check(LiveModeCommand.stopOrCommand("Anita, 5 dakika sonra beni uyar")!=null,"Live relative");
  check(LiveModeCommand.stopOrCommand("Hatırlatıcılarımı söyle")!=null,"Live list");
  check(!LiveModeCommand.fast("Hatırlatıcı kur, 5 dakika sonra telefonu aç"),"no partial execution");
  System.out.println(n+" reminder command fixtures passed");
 }
}
