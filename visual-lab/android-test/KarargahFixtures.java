package com.white.anita;

public final class KarargahFixtures {
 static void check(boolean ok,String context){if(!ok)throw new AssertionError(context);}
 public static void main(String[] args){
  for(String s:new String[]{"Anita, karargâhı aç","karargah","karargah modu","Karargâh moduna geç","hey Anita karargahı aç.","komuta merkezini aç"})check(KarargahCommand.open(s),s);
  for(String s:new String[]{"Karargah nasıl çalışır?","karargahı açma","karargahı açabilir misin diye sordu","karargahı aç?","YouTube","anita",null})check(!KarargahCommand.open(s),s);
  check("Anita, karargahı aç".equals(LiveModeCommand.stopOrCommand("Anita, karargahı aç")),"Live complete command");
  check(!LiveModeCommand.fast("karargahı aç"),"Do not execute on partial speech");
  check(LiveModeCommand.bareApp("karargah")==null,"Not an application alias");
  System.out.println("16 karargah cases passed");
 }
}
