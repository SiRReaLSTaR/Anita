package com.white.anita;
public final class MicHandoffFixtures {
    private static void check(MicHandoff.Tap expected,boolean pending,boolean listening,boolean wake){
        if(MicHandoff.route(pending,listening,wake)!=expected)throw new AssertionError();
    }
    public static void main(String[] args){
        check(MicHandoff.Tap.START,false,false,false);
        check(MicHandoff.Tap.TAKE_OVER,false,true,true);
        check(MicHandoff.Tap.TAKE_OVER,false,false,true);
        check(MicHandoff.Tap.STOP,false,true,false);
        check(MicHandoff.Tap.KEEP_PENDING,true,true,true);
        if(MicHandoff.FROM_WAKE_MS<500||MicHandoff.RETRY_BUSY_MS<MicHandoff.FROM_WAKE_MS)throw new AssertionError();
        System.out.println("PASS: manual tap takes over automatic turn, duplicate taps coalesce, busy retry waits.");
    }
}
