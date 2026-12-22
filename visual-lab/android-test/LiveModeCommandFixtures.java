package com.white.anita;
final class LiveModeCommandFixtures {
 public static void main(String[] args){
  for(String s:new String[]{"Gemini Live aç","Anita Gemini Live'ı aç","Anita canlı sesli sohbeti başlat","Anita canlı sohbete geç","canlı sohbeti aç","Canlı mod","canlı modu aç","Anita Cemina Live’ı aç","Anita Gemini liveı aç","Gemini layvı aç","Anita Ceminay layf aç"})
   if(!LiveModeCommand.start(s))throw new AssertionError(s);
  for(String s:new String[]{"Gemini Live açma","Gemini Live hakkında anlat","Gemini’yi aç","YouTube’u aç","canlı sohbet açma","canlı sohbete geçme"})if(LiveModeCommand.start(s))throw new AssertionError(s);
  for(String s:new String[]{"Anita YouTube'u aç","Anita ekran görüntüsü al","Anita ekran parlaklığını yüzde yirmi yap","Anita komut: sesi kıs"})
   if(LiveModeCommand.stopOrCommand(s)==null)throw new AssertionError(s);
  for(String s:new String[]{"YouTube'u aç","Anita YouTube'u açma","Anita tableti kilitle","Anita parlaklığı yüzde yüz yirmi yap","Anita YouTube'u açabilir misin?"})
   if(LiveModeCommand.stopOrCommand(s)!=null)throw new AssertionError(s);
  if(!"".equals(LiveModeCommand.stopOrCommand("Anita Gemini Live'ı kapat")))throw new AssertionError("stop");
  if(!"".equals(LiveModeCommand.stopOrCommand("Anita canlı sohbeti kapat")))throw new AssertionError("Turkish stop");
  System.out.println("Live mode command fixtures passed.");
 }
}
