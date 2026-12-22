package com.white.anita;
import java.util.*;
public final class WakeHandoffFixtures {
    static class Mock implements WakeHandoff.Host {
        final WakeHandoff g=new WakeHandoff(this);
        int wakeMic, commandMic, failures, starts, stops; boolean fromWake;
        long now;
        final TreeMap<Long,List<Runnable>> timer=new TreeMap<>();
        void need(boolean x){if(!x)throw new AssertionError("wake="+wakeMic+" cmd="+commandMic);}
        public void startWake(int token){need(wakeMic==0&&commandMic==0);wakeMic=token;}
        public void stopWake(int token){need(wakeMic==token||wakeMic==0);stops++;}
        void ack(){int id=wakeMic;wakeMic=0;g.stopped(id);}
        public void startCommand(boolean auto){need(wakeMic==0&&commandMic==0);commandMic=1;starts++;fromWake=auto;}
        public void stopCommand(){commandMic=0;g.commandFinished();}
        public void schedule(long ms,Runnable task){timer.computeIfAbsent(now+ms,k->new ArrayList<>()).add(task);}
        public void wakeUnavailable(){failures++;}
        void await(long elapsed){long end=now+elapsed;while(!timer.isEmpty()&&timer.firstKey()<=end){now=timer.firstKey();for(Runnable r:timer.pollFirstEntry().getValue())r.run();}now=end;}
        void arm(){g.setVisible(true);g.setEnabled(true);g.started(wakeMic);need(g.isWakeActive());}
        void finish(){commandMic=0;g.commandFinished();}
    }
    public static void main(String[] args){
        Mock m=new Mock();m.g.setVisible(true);m.g.tap();m.need(m.starts==1&&!m.fromWake);m.finish();m.await(800);m.need(m.wakeMic==0);
        m.arm();int first=m.wakeMic;m.g.detected(first);m.need(m.commandMic==0);m.ack();m.need(m.commandMic==1&&m.fromWake);
        m.g.detected(first);m.need(m.starts==2);m.finish();m.await(800);m.g.started(m.wakeMic);int second=m.wakeMic;
        m.g.detected(first);m.need(m.wakeMic==second&&m.commandMic==0);
        m.g.tap();m.g.tap();m.need(m.commandMic==0);m.ack();m.need(m.commandMic==1&&!m.fromWake);m.finish();
        m.await(800);m.g.started(m.wakeMic);m.g.setBusy(true);m.g.detected(m.wakeMic);m.ack();m.await(1000);m.need(m.wakeMic==0&&m.commandMic==0);
        m.g.setBusy(false);m.g.started(m.wakeMic);m.g.detected(m.wakeMic);m.g.setVisible(false);m.ack();m.await(1000);m.need(m.wakeMic==0&&m.commandMic==0);
        m.g.setVisible(true);m.g.started(m.wakeMic);m.g.tap();m.await(2050);m.need(m.failures==1&&m.commandMic==0);m.ack();m.g.tap();m.need(m.commandMic==1&&!m.fromWake);
        m.g.close();m.need(m.commandMic==0);m.await(3000);m.need(m.wakeMic==0);
        Mock q=new Mock();q.g.setVisible(true);q.g.setEnabled(true);q.await(60001);q.need(q.failures==1&&q.commandMic==0);q.ack();q.g.tap();q.need(q.commandMic==1);
        Mock z=new Mock();z.arm();z.g.detected(z.wakeMic);z.g.setEnabled(false);z.ack();z.need(z.commandMic==0);z.g.tap();z.need(z.commandMic==1&&!z.fromWake);
        Mock stale=new Mock();stale.g.setEnabled(true);stale.g.tapFromSurface();stale.need(stale.commandMic==1&&stale.wakeMic==0&&!stale.fromWake);stale.finish();stale.await(800);stale.need(stale.wakeMic>0);
        System.out.println("WakeHandoff: exclusive microphone, stale callbacks, tap priority, silence, background and timeout passed.");
    }
}
