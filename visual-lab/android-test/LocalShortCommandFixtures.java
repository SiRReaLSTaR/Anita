package com.white.anita;
public final class LocalShortCommandFixtures {
 public static void main(String[] args){
  String[][] cases={{"kaɾaɾt","karart"},{"paɾlat","parlat"},{"sesi kɯs","sesi kıs"},{"sesi fulle","sesi fulle"},{"ʃaɾʒ","şarj"},{"anita instaɡɾam ɯ at͡ʃ","Instagram aç"},{"tiktok u at͡ʃ","TikTok aç"},{"jutup u at͡ʃ","YouTube aç"},{"vatsap ɯ at͡ʃ","WhatsApp aç"},{"opeɾa jɯ at͡ʃ","Opera aç"},{"plej stor at͡ʃ","Play Store aç"},{"instaɡɾam","Instagram aç"},{"tiktok","TikTok aç"},{"gemini","Gemini aç"}};
  for(String[] c:cases){String actual=LocalShortCommand.match(c[0]);if(!c[1].equals(actual))throw new AssertionError(c[0]+" => "+actual);}
  for(String c:new String[]{"kaɾaɾtma","sesi kɯsma","ekranı paylaş","ıstediɣim karart","instaɡɾam at͡ʃma","paɾlat diye söyle","anita",""})
   if(LocalShortCommand.match(c)!=null)throw new AssertionError("unsafe: "+c);
  String[][] grammar={{"Anita Instagram’ı aç","Instagram aç"},{"TikTok'u aç","TikTok aç"},{"Ekranı karart","karart"},{"Sesi fulle","sesi fulle"},{"Şarj kaç?","şarj"},{"WhatsApp'ı aç","WhatsApp aç"},{"Instagram","Instagram aç"},{"Gemini","Gemini aç"}};
  for(String[] c:grammar)if(!c[1].equals(LocalShortCommand.normalizedIntent(c[0])))throw new AssertionError(c[0]);
  LocalCommandCrosscheck cross=new LocalCommandCrosscheck();
  if(cross.local("karart",1000)!=null||!Long.valueOf(300).equals(cross.cloud("karart",1300)))throw new AssertionError("local ahead");
  if(cross.cloud("parlat",2000)!=null||!Long.valueOf(-100).equals(cross.local("parlat",2100)))throw new AssertionError("cloud ahead");
  if(cross.local("karart",3000)!=null||cross.cloud("parlat",3100)!=null)throw new AssertionError("different intent");
  if(cross.local("karart",4000)!=null||cross.cloud("karart",7000)!=null)throw new AssertionError("stale intent");
  System.out.println("LocalShortCommand: "+(cases.length+grammar.length)+" positive cases and negative commands passed");
 }
}