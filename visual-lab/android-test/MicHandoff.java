package com.white.anita;

final class MicHandoff {
    enum Tap { START, TAKE_OVER, STOP, KEEP_PENDING }
    static Tap route(boolean waitingForManual,boolean activeCommand,boolean fromWake){
        if(waitingForManual)return Tap.KEEP_PENDING;
        if(fromWake)return Tap.TAKE_OVER;
        return activeCommand?Tap.STOP:Tap.START;
    }
    static final long FROM_WAKE_MS=780L;
    static final long RETRY_BUSY_MS=950L;
}
