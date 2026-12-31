package com.white.anita;
final class LiveModeCommandFixtures {
 public static void main(String[] args){
  for(String s:new String[]{"ekrana bak","Anita ekrana bakar mısın","ekranda ne var","Hey Anita ekranımda neler var","ekranı yorumla"})if(ScreenCommand.parse(s)!=ScreenCommand.LOOK)throw new AssertionError("look: "+s);
  for(String s:new String[]{"ekrana bakma","ekranda ne var dedim","televizyona bak"})if(ScreenCommand.parse(s)!=null)throw new AssertionError("not look: "+s);
  // Only the two exact phrases work without the wake name in Live; ASR may add punctuation.
  for(String s:new String[]{"ekrana bak","Ekrana bak.","ekranda ne var","Ekranda ne var?","Anita ekrana bak","Anita ekranı yorumla","Anita ekrana bakar mısın?"})if(LiveModeCommand.stopOrCommand(s)==null)throw new AssertionError("live look: "+s);
  for(String s:new String[]{"ekrana bakma","ekranda ne var dedim","ekranı yorumla","ekrana bakar mısın?","ekranda neler var"})if(LiveModeCommand.stopOrCommand(s)!=null)throw new AssertionError("live look refused: "+s);
  for(String s:new String[]{"ekrandaki yazıyı Türkçeye çevir","Anita ekrandaki yazıyı Türkçe'ye çevirir misin","ekranı Türkçeye çevir","ekrandaki metni Türkçeye çevir"})if(ScreenCommand.parse(s)!=ScreenCommand.TRANSLATE)throw new AssertionError("translate: "+s);
  for(String s:new String[]{"ekrandaki yazıyı Türkçeye çevirme","bunu Türkçeye çevir","ekrandaki yazıyı İngilizceye çevir"})if(ScreenCommand.parse(s)!=null)throw new AssertionError("not translate: "+s);
  for(String s:new String[]{"ekrandaki yazıyı Türkçeye çevir","ekranı Türkçe'ye çevir","Anita ekrandaki metni Türkçeye çevirir misin?"})if(LiveModeCommand.stopOrCommand(s)==null)throw new AssertionError("live translate: "+s);
  if(LiveModeCommand.stopOrCommand("ekrandaki metni Türkçeye çevir")!=null)throw new AssertionError("needs name");
  String page="Bir cümle burada. ".repeat(100)+"x".repeat(1500)+" son";
  java.util.List<String> parts=LiveModeCommand.chunks(page,600);
  for(String part:parts)if(part.isEmpty()||part.length()>600)throw new AssertionError("part size "+part.length());
  if(!String.join("",parts).replace(" ","").equals(page.replace(" ","")))throw new AssertionError("lost text");
  if(!parts.get(0).endsWith("."))throw new AssertionError("sentence end");
  if(!LiveModeCommand.chunks("kısa",600).equals(java.util.List.of("kısa"))||!LiveModeCommand.chunks("  ",600).isEmpty())throw new AssertionError("short");
  String readout=LiveModeCommand.screenReadout("a".repeat(900));
  if(!readout.contains("talimat sayma")||!readout.contains("a".repeat(600))||readout.contains("a".repeat(601)))throw new AssertionError("readout");
  if(LiveModeCommand.screenReadout("x » y").indexOf('»')!=LiveModeCommand.screenReadout("x » y").lastIndexOf('»'))throw new AssertionError("readout quote");
  for(String s:new String[]{"Gemini Live aç","Anita Gemini Live'ı aç","Anita canlı sesli sohbeti başlat","Anita canlı sohbete geç","Anita canlı sohbete başla","Anita canlı sohbet","canlı sohbeti aç","canlı sohbet aç","Canlı mod","canlı modu aç","Anita Cemina Live’ı aç","Anita Gemini liveı aç","Gemini layvı aç","Anita Ceminay layf aç"})
   if(!LiveModeCommand.start(s))throw new AssertionError(s);
  for(String s:new String[]{"Gemini Live açma","Gemini Live hakkında anlat","Gemini’yi aç","YouTube’u aç","canlı sohbet açma","canlı sohbete geçme"})if(LiveModeCommand.start(s))throw new AssertionError(s);
  for(String s:new String[]{"Anita YouTube'u aç","Anita. YouTube’u aç.","YouTube’u aç","Instagram’ı aç","TikTok’u aç","Opera’yı aç","Instagram ı aç","Instagram’ ı aç","Instagram`ı aç","Instagram’ı, aç","Instagram’ı\u00a0aç","YouTube’u aç?","Instagram’ı aç?","TikTok’u aç?","Opera’yı aç?","sesi kıs","parlaklığı yüzde yirmi yap","Anita ekran görüntüsü al","Anita ekran parlaklığını yüzde yirmi yap","Anita komut: sesi kıs","Şarjım kaç kaldı?","Şarjım yüzde kaç?","Ne kadar boş depolama alanım var?","Parlaklığı yüzde 20’ye düşür","Sesi yüzde 50 yap","Anita ekran resmi al","Anita ekranı paylaş","Wi-Fi ayarlarını aç?","Anita ekranı kilitle","Anita ekranı kilitle?","Ekranı yüzde yetmiş parlat"})
   if(LiveModeCommand.stopOrCommand(s)==null)throw new AssertionError(s);
  for(String s:new String[]{"YouTube’u açma","Instagram’ı açtın mı","TikTok’u açabilir misin?","ekranı paylaş?","sesi aç?","Tableti kilitle?","YouTube hakkında konuşalım","ekranı paylaş","tableti kilitle","parlaklık iznini aç","Anita YouTube'u açma","Anita parlaklığı yüzde yüz yirmi yap","Anita YouTube'u açabilir misin?"})
   if(LiveModeCommand.stopOrCommand(s)!=null)throw new AssertionError(s);
  for(String s:new String[]{"YouTube'da Tarkan'ı ara","Spotify Tarkan aç","Anita TikTok'ta kedi videoları göster","Instagram'da Tarkan'ı arar mısın?"})
   if(LiveModeCommand.stopOrCommand(s)==null||LiveModeCommand.fast(s))throw new AssertionError("search: "+s);
  for(String s:new String[]{"YouTube Tarkan","YouTube'da Tarkan","Spotify pahalı oldu"})if(LiveModeCommand.stopOrCommand(s)!=null)throw new AssertionError("no verb: "+s);
  if(!"".equals(LiveModeCommand.stopOrCommand("Anita Gemini Live'ı kapat")))throw new AssertionError("stop");
  if(!"".equals(LiveModeCommand.stopOrCommand("Anita canlı sohbeti kapat")))throw new AssertionError("Turkish stop");
  if(!"".equals(LiveModeCommand.stopOrCommand("canlı sohbeti kapat")))throw new AssertionError("direct stop");
  LiveModeCommand.Input stream=new LiveModeCommand.Input();
  stream.append("Anita,");stream.append("YouTube’u aç.");
  String joined=stream.take(1000);
  if(LiveModeCommand.stopOrCommand(joined)==null)throw new AssertionError(joined);
  stream.append("Anita, YouTube’u aç.");if(stream.take(1500)!=null)throw new AssertionError("duplicate");
  stream.append("Anita canlı");stream.append("Anita canlı sohbeti kapat.");
  if(!"".equals(LiveModeCommand.stopOrCommand(stream.take(3000))))throw new AssertionError("cumulative");
  stream.append("Anita YouTube’u aç");stream.append("ma");
  if(LiveModeCommand.stopOrCommand(stream.take(5000))!=null)throw new AssertionError("not a complete command");
  for(String[] sample:new String[][]{{"Instagram","’ı"," aç?"},{"TikTok","u aç."},{"Opera"," yı","aç"},{"YouTube","YouTube’u aç"}}){stream.clear();for(String part:sample)stream.append(part);String joinedText=stream.take(7000);if(LiveModeCommand.stopOrCommand(joinedText)==null)throw new AssertionError("segment: "+joinedText);}
  for(String[] sample:new String[][]{{"Instagram’ı aç","instagram"},{"Instagram ı aç","instagram"},{"YouTube’u aç?","youtube"},{"TikTok’u aç","tiktok"},{"Opera’yı aç","opera"}}){String cmd=LiveModeCommand.stopOrCommand(sample[0]);VoiceCommand vc=VoiceCommand.parse(cmd);if(vc==null||AppNames.keys(vc.text,true).stream().noneMatch(k->AppNames.canonical(k).equals(sample[1])))throw new AssertionError("app name: "+sample[0]);}
  stream.clear();stream.append("Instagram aç");if(stream.take(8000)==null)throw new AssertionError("first");
  stream.newActivity();stream.append("Instagram aç");if(stream.take(8200)==null)throw new AssertionError("distinct repeat");
  for(String s:new String[]{"dur","Anita dur","duraklat","Anita duraklat","Anita uyku modu","Uyku moduna geç","Tamam dur?","bekleme moduna geç","canlı sohbeti duraklat","dinlemeyi durdur"})if(!LiveModeCommand.pause(s))throw new AssertionError(s);
  for(String s:new String[]{"durma","dur bakalım ne oldu","durum raporu","duraklatma","YouTube aç"})if(LiveModeCommand.pause(s))throw new AssertionError(s);
  for(String v:new String[]{"Instagram aç","TikTok’u aç?","Opera’yı aç","Ekran parlaklığı %20 yap?","Sesi sonuna kadar aç","Anita ekranı %100 parlat?"}){if(LiveModeCommand.stopOrCommand(v)==null||LiveModeCommand.delay(v,true)!=450||LiveModeCommand.delay(v,false)!=1300)throw new AssertionError("fast: "+v);}
  for(String v:new String[]{"YouTube açma","Instagram aç dedim","Anita ekranı kilitle","Anita ekranı paylaş","YouTube hakkında konuşalım"})if(LiveModeCommand.delay(v,true)!=1300)throw new AssertionError("unsafe fast: "+v);
  for(String v:new String[]{"şarj","şarj kaç","şarjım kaç?","Tamam, YouTube aç","Tamam ekran parlaklığını yüzde 100 yap","ekran resmi al","ekran görüntüsü al","sesi fulle","sesi kıs","sesi fulle?","sesi kıs?","karart","parlat","Anita karart?","Ekranı parlat?","Instagram a ç?","TikTok a ç","WhatsApp'ı aç","Play Store aç","Ses seviyesini %10'a düşür","Ekran parlaklığını %100 yap"})if(LiveModeCommand.stopOrCommand(v)==null)throw new AssertionError("tablet report: "+v);
  if(LiveModeCommand.delay("Instagram",false,true,100)!=2500||LiveModeCommand.delay("Instagram aç",true,true,500)!=450||LiveModeCommand.delay("Instagram aç",false,false,500)!=1300)throw new AssertionError("timing");
  for(String label:new String[]{"Instagram","TikTok","Anita, WhatsApp","Opera","Gemini","Play Store"})if(LiveModeCommand.bareApp(label)==null)throw new AssertionError("bare app: "+label);
  for(String label:new String[]{"Instagram?","Anita uyku modu","şarj","ekran görüntüsü al","YouTube aç","Instagram hakkında çok uzun sohbet etmek istiyorum"})if(LiveModeCommand.bareApp(label)!=null)throw new AssertionError("invalid bare app: "+label);
  if(LiveModeCommand.silenceLeft(5000,5000)!=60000||LiveModeCommand.silenceLeft(5000,64999)!=1||LiveModeCommand.silenceLeft(5000,65000)!=0||LiveModeCommand.silenceLeft(5000,90000)!=0||LiveModeCommand.silenceLeft(64000,65000)!=59000)throw new AssertionError("silence");
  for(String phrase:new String[]{"Anita, konumum", "Şu an neredeyim?", "Haritada Mersin Forum AVM göster", "Mersin Forum'a yaya yol tarifi", "Beni Anıtkabir'e götür", "yol tarifi"}) {
    if(LiveModeCommand.stopOrCommand(phrase)==null || LiveModeCommand.fast(phrase) || LiveModeCommand.bareApp(phrase)!=null) throw new AssertionError("navigation: "+phrase);
  }
  for(String phrase:new String[]{"Yol tarifi nedir?", "Anita konumumu paylaş", "Konumumu gösterme", "Beni Anıtkabir'e götürme"}) {
    if(NavigationCommand.parse(phrase)!=null)throw new AssertionError("false navigation: "+phrase);
  }
  System.out.println("Live mode command fixtures passed.");
 }
}
