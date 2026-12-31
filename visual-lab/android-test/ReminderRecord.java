package com.white.anita;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
final class ReminderRecord {
 final int id; final long when; final String title;
 ReminderRecord(int id,long when,String title){this.id=id;this.when=when;this.title=title;}
 String encode(){return id+"|"+when+"|"+Base64.getEncoder().encodeToString(title.getBytes(StandardCharsets.UTF_8));}
 static ReminderRecord decode(String line){
  try{String[] p=line.split("\\|",3);if(p.length!=3)return null;int id=Integer.parseInt(p[0]);long when=Long.parseLong(p[1]);
   String title=new String(Base64.getDecoder().decode(p[2]),StandardCharsets.UTF_8);
   return id>0&&when>0&&!title.isEmpty()&&title.length()<=100?new ReminderRecord(id,when,title):null;
  }catch(RuntimeException e){return null;}
 }
 boolean due(long now){return when<=now;}
 boolean same(String text,long target){return title.equalsIgnoreCase(text)&&Math.abs(when-target)<=60000;}
}
