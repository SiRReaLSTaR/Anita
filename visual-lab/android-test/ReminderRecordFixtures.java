package com.white.anita;
public final class ReminderRecordFixtures {
 public static void main(String[] args){
  ReminderRecord r=new ReminderRecord(42,1798713600000L,"Dilan'ı ara | Türkçe 😊");
  ReminderRecord copy=ReminderRecord.decode(r.encode());
  if(copy==null||copy.id!=r.id||copy.when!=r.when||!copy.title.equals(r.title))throw new AssertionError("persistence round trip");
  if(ReminderRecord.decode("bad")!=null||ReminderRecord.decode("0|2|YQ==")!=null||ReminderRecord.decode("1|-2|YQ==")!=null)throw new AssertionError("bad persisted entry");
  if(!r.due(r.when)||r.due(r.when-1))throw new AssertionError("deadline");
  if(!r.same(r.title,r.when+30000)||r.same("Other",r.when)||r.same(r.title,r.when+120000))throw new AssertionError("duplicate rules");
  System.out.println("Reminder persistence, due and duplicate fixtures passed");
 }
}
