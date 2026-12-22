package com.white.anita;

/**
 * Microphone ownership protocol for an optional wake word engine.
 * The coordinator and all engine callbacks run on the Android main thread.
 * A stop acknowledgement MUST mean AudioRecord is stopped/released.
 * No command recognizer can start before that ack.
 */
final class WakeHandoff {
    interface Host {
        void startWake(int token);
        void stopWake(int token);
        void startCommand(boolean fromWake);
        void stopCommand();
        void schedule(long delayMs,Runnable callback);
        void wakeUnavailable();
    }
    private enum State { OFF, STARTING, ARMED, RELEASING, COMMAND, COOLDOWN }
    private final Host host;
    private State state=State.OFF;
    private boolean enabled, visible, externalBusy, pendingCommand, pendingWake, closed;
    private int token, epoch;
    WakeHandoff(Host host){this.host=host;}
    boolean isWakeActive(){return state==State.STARTING||state==State.ARMED||state==State.RELEASING;}
    boolean isCommand(){return state==State.COMMAND;}
    void setEnabled(boolean enabled){if(closed)return;this.enabled=enabled;if(!enabled&&pendingWake){pendingCommand=false;pendingWake=false;}reconcile();}
    void setVisible(boolean visible){
        if(closed)return;
        this.visible=visible;
        if(!visible){pendingCommand=false;if(state==State.COMMAND){state=State.OFF;host.stopCommand();}}
        reconcile();
    }
    void setBusy(boolean busy){if(closed)return;externalBusy=busy;if(busy){pendingCommand=false;pendingWake=false;}reconcile();}
    void tapFromSurface(){if(closed)return;visible=true;tap();}
    void tap(){
        if(closed||!visible||externalBusy)return;
        if(state==State.COMMAND){host.stopCommand();return;}
        pendingCommand=true;pendingWake=false;
        if(state==State.STARTING||state==State.ARMED){release();return;}
        if(state==State.RELEASING)return;
        startCommand();
    }
    void started(int id){if(id!=token||state!=State.STARTING)return;state=State.ARMED;reconcile();}
    void detected(int id){
        if(id!=token||state!=State.ARMED||!eligible())return;
        pendingCommand=true;pendingWake=true;release();
    }
    void failed(int id){
        if(id!=token||!(state==State.STARTING||state==State.ARMED))return;
        enabled=false;host.wakeUnavailable();release();
    }
    void stopped(int id){
        if(id!=token||state!=State.RELEASING)return;
        state=State.OFF;epoch++;
        if(!closed&&pendingCommand&&visible&&!externalBusy){startCommand();return;}
        pendingCommand=false;pendingWake=false;
        if(!closed)cooldown();
    }
    void commandFinished(){
        if(state!=State.COMMAND)return;
        if(closed){state=State.OFF;return;}
        // Let Android release SoundTrigger/SpeechRecognizer and settle TTS.
        cooldown();
    }
    void close(){
        if(closed)return;
        closed=true;pendingCommand=false;pendingWake=false;enabled=false;visible=false;
        if(state==State.COMMAND){state=State.OFF;host.stopCommand();}
        else if(state==State.ARMED||state==State.STARTING)release();
        else if(state!=State.RELEASING){state=State.OFF;epoch++;}
    }
    private boolean eligible(){return enabled&&visible&&!externalBusy&&!closed;}
    private void reconcile(){
        if(!eligible()){
            if(state==State.STARTING||state==State.ARMED)release();
            else if(state==State.COOLDOWN){state=State.OFF;epoch++;}
        }else if(state==State.OFF){
            state=State.STARTING;
            final int id=++token;
            host.startWake(id);
            host.schedule(60000,()->{if(id==token&&state==State.STARTING)failed(id);});
        }
    }
    private void release(){
        if(state!=State.STARTING&&state!=State.ARMED)return;
        state=State.RELEASING;
        final int id=token;
        host.stopWake(id);
        host.schedule(2000,()->{
            if(id!=token||state!=State.RELEASING||closed)return;
            // Do not hand over a microphone that is still in use.
            enabled=false;pendingCommand=false;pendingWake=false;host.wakeUnavailable();
            host.stopWake(id);
        });
    }
    private void startCommand(){
        if(closed||!visible||externalBusy||state==State.RELEASING||isWakeActive())return;
        final boolean fromWake=pendingWake;
        pendingCommand=false;pendingWake=false;
        state=State.COMMAND;epoch++;
        host.startCommand(fromWake);
    }
    private void cooldown(){
        state=State.COOLDOWN;
        final int id=++epoch;
        host.schedule(750,()->{
            if(id!=epoch||state!=State.COOLDOWN||closed)return;
            state=State.OFF;reconcile();
        });
    }
}
