package com.white.anita;
public final class KarargahLiveFixtures {
 static void eq(Object a,Object b){if(!a.equals(b))throw new AssertionError(a+" != "+b);}
 public static void main(String[] a){
  eq(KarargahLiveControl.phase(false,false,false,false,false,false,false,"idle"),KarargahLiveControl.Phase.OFF);
  eq(KarargahLiveControl.phase(true,false,false,false,false,true,false,"idle"),KarargahLiveControl.Phase.READY);
  eq(KarargahLiveControl.phase(true,false,true,false,false,true,false,"idle"),KarargahLiveControl.Phase.CONNECTING);
  eq(KarargahLiveControl.phase(true,true,false,false,false,true,false,"starting"),KarargahLiveControl.Phase.CONNECTING);
  eq(KarargahLiveControl.phase(true,true,false,false,false,true,false,"listening"),KarargahLiveControl.Phase.LISTENING);
  eq(KarargahLiveControl.phase(true,true,false,false,false,true,false,"speaking"),KarargahLiveControl.Phase.SPEAKING);
  eq(KarargahLiveControl.phase(true,true,false,true,false,true,false,"speaking"),KarargahLiveControl.Phase.PAUSED);
  eq(KarargahLiveControl.phase(true,true,false,true,true,true,false,"idle"),KarargahLiveControl.Phase.CONNECTING);
  eq(KarargahLiveControl.phase(true,true,false,false,false,false,false,"speaking"),KarargahLiveControl.Phase.BUSY);
  eq(KarargahLiveControl.phase(true,false,false,false,false,true,true,"idle"),KarargahLiveControl.Phase.BUSY);
  eq(KarargahLiveControl.action(KarargahLiveControl.Phase.OFF),KarargahLiveControl.Action.CONFIGURE);
  eq(KarargahLiveControl.action(KarargahLiveControl.Phase.READY),KarargahLiveControl.Action.START);
  eq(KarargahLiveControl.action(KarargahLiveControl.Phase.PAUSED),KarargahLiveControl.Action.START);
  eq(KarargahLiveControl.action(KarargahLiveControl.Phase.CONNECTING),KarargahLiveControl.Action.CANCEL);
  eq(KarargahLiveControl.action(KarargahLiveControl.Phase.LISTENING),KarargahLiveControl.Action.PAUSE);
  eq(KarargahLiveControl.action(KarargahLiveControl.Phase.SPEAKING),KarargahLiveControl.Action.PAUSE);
  eq(KarargahLiveControl.action(KarargahLiveControl.Phase.BUSY),KarargahLiveControl.Action.WAIT);
  System.out.println("17 Karargah Live control fixtures passed");
 }
}
