package com.white.anita;
public class LocalReactionFixtures {
 public static void main(String[] args){
  for(String x:new String[]{"Anita beğendim","çok güzel ortak","Beğenmedim","aynen","onaylıyorum","tamamdır"}){
   if(LocalReaction.reply(x)==null)throw new AssertionError(x);
  }
  for(String x:new String[]{"YouTube'da çok güzel manzara bul","beğendim ama açma","güzel bir resim oluştur","aynen demedim"}){
   if(LocalReaction.reply(x)!=null)throw new AssertionError(x);
  }
  System.out.println("10 local reaction cases passed");
 }
}
