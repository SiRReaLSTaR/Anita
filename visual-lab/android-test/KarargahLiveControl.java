package com.white.anita;

/** Read-only phase reduction; one shared floating service owns every actual microphone operation. */
final class KarargahLiveControl {
 enum Phase{OFF,READY,CONNECTING,LISTENING,SPEAKING,PAUSED,BUSY}
 enum Action{CONFIGURE,START,CANCEL,PAUSE,WAIT}
 static Phase phase(boolean enabled,boolean session,boolean starting,boolean paused,boolean pending,boolean visible,boolean busy,String motion){
  if(!enabled)return Phase.OFF;
  if(!visible)return Phase.BUSY;
  if(starting||pending)return Phase.CONNECTING;
  if(paused)return Phase.PAUSED;
  if(session){if("speaking".equals(motion))return Phase.SPEAKING;if("listening".equals(motion))return Phase.LISTENING;return Phase.CONNECTING;}
  return busy?Phase.BUSY:Phase.READY;
 }
 static Action action(Phase p){
  switch(p){
   case OFF:return Action.CONFIGURE;
   case READY:case PAUSED:return Action.START;
   case CONNECTING:return Action.CANCEL;
   case LISTENING:case SPEAKING:return Action.PAUSE;
   default:return Action.WAIT;
  }
 }
}
