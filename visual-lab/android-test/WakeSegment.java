package com.white.anita;

import java.text.Normalizer;
import java.util.Arrays;

/** Bounded 20ms PCM frames. No file/log/network output. */
final class WakeSegment {
    static final int FRAME=320, MAX=75, MIN=9, PRE=5, TAIL=10;
    private final short[] pre=new short[PRE*FRAME], speech=new short[(PRE+MAX+TAIL)*FRAME];
    private int preCount,preIndex,frames,quiet,loud;
    private double noise=120;
    private boolean active,overflow;
    static boolean exactName(String phones){
        if(phones==null)return false;
        String p=Normalizer.normalize(phones,Normalizer.Form.NFD)
            .replaceAll("\\p{M}","").replace("ː","").replace("ˑ","")
            .replace('ɑ','a').replace('ɐ','a').replace('ɪ','i').replace("ʰ","")
            .trim().replaceAll("a+","a");
        return "anita".equals(p);
    }
    float[] accept(short[] frame){
        if(frame.length!=FRAME)throw new IllegalArgumentException();
        double e=0;for(short x:frame)e+=(double)x*x;
        double rms=Math.sqrt(e/FRAME);
        boolean speaking=rms>Math.max(190,noise*2.6);
        if(!active){
            if(!speaking)noise=.95*noise+.05*Math.min(2000,Math.max(30,rms));
            pushPre(frame);loud=speaking?loud+1:0;
            if(loud<2)return null;
            active=true;quiet=0;frames=0;overflow=false;
            for(int k=0;k<preCount;k++){
                int i=(preIndex-preCount+k+PRE)%PRE;
                System.arraycopy(pre,i*FRAME,speech,frames++*FRAME,FRAME);
            }
            return null;
        }
        if(!overflow&&frames<PRE+MAX)System.arraycopy(frame,0,speech,frames++*FRAME,FRAME);
        else overflow=true;
        quiet=speaking?0:quiet+1;
        if(quiet<TAIL)return null;
        float[] result=null;
        int voiced=frames-quiet;
        if(!overflow&&voiced>=MIN&&frames<=PRE+MAX){
            result=new float[frames*FRAME];
            for(int i=0;i<result.length;i++)result[i]=speech[i]/32768f;
        }
        reset();return result;
    }
    private void pushPre(short[] f){
        System.arraycopy(f,0,pre,preIndex*FRAME,FRAME);preIndex=(preIndex+1)%PRE;
        preCount=Math.min(PRE,preCount+1);
    }
    void reset(){active=false;overflow=false;frames=quiet=loud=preCount=preIndex=0;
        Arrays.fill(speech,(short)0);Arrays.fill(pre,(short)0);}
}
