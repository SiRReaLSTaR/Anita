package com.white.anita;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import com.k2fsa.sherpa.onnx.*;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/** Experimental shadow detector: PCM comes from GeminiLive's existing AudioRecord.
 * This class never opens a microphone, stores audio, transmits audio or performs an action.
 */
final class LiveLocalProbe {
    interface Listener {void candidate(String command,long elapsedMs);}
    private final Context context;
    private final Listener listener;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final AtomicBoolean closed=new AtomicBoolean(),busy=new AtomicBoolean(true);
    private final WakeSegment segment=new WakeSegment();
    private final short[] frame=new short[WakeSegment.FRAME];
    private int at;
    private OfflineRecognizer recognizer; // worker-only
    private volatile long generation;
    private volatile boolean enabled;
    LiveLocalProbe(Context c,Listener l){
        context=c.getApplicationContext();listener=l;
        worker.execute(()->{
            try{
                if(closed.get())return;
                OfflineRecognizerConfig cfg=new OfflineRecognizerConfig();
                FeatureConfig f=new FeatureConfig();f.setSampleRate(16000);f.setFeatureDim(80);cfg.setFeatConfig(f);
                OfflineModelConfig model=cfg.getModelConfig();
                model.getZipformerCtc().setModel("wake/model.int8.onnx");
                model.setTokens("wake/tokens.txt");model.setNumThreads(1);model.setDebug(false);model.setProvider("cpu");
                cfg.setDecodingMethod("greedy_search");
                recognizer=new OfflineRecognizer(context.getAssets(),cfg);enabled=true;
            }catch(RuntimeException|LinkageError e){enabled=false;}
            finally{busy.set(false);}
        });
    }
    // Both accept and skip are called on the capture thread. No work blocks the microphone.
    void skip(){generation++;at=0;segment.reset();Arrays.fill(frame,(short)0);}
    void accept(byte[] pcm,int n){
        if(closed.get()||!enabled)return;
        if(n<0||n>pcm.length||(n&1)!=0){skip();return;}
        for(int i=0;i<n;i+=2){
            frame[at++]=(short)((pcm[i]&255)|(pcm[i+1]<<8));
            if(at!=frame.length)continue;
            at=0;
            float[] audio=segment.accept(frame);
            if(audio==null)continue;
            final long epoch=++generation,started=SystemClock.elapsedRealtime();
            if(!busy.compareAndSet(false,true)){Arrays.fill(audio,0f);continue;}
            try{
                worker.execute(()->{
                    OfflineStream stream=null;
                    try{
                        if(closed.get()||generation!=epoch)return;
                        stream=recognizer.createStream();stream.acceptWaveform(audio,16000);recognizer.decode(stream);
                        String command=LocalShortCommand.match(recognizer.getResult(stream).getText());
                        long elapsed=SystemClock.elapsedRealtime()-started;
                        if(command!=null&&elapsed<=2000)main.post(()->{if(!closed.get()&&generation==epoch)listener.candidate(command,elapsed);});
                    }catch(RuntimeException|LinkageError e){enabled=false;}
                    finally{if(stream!=null)stream.release();Arrays.fill(audio,0f);busy.set(false);}
                });
            }catch(java.util.concurrent.RejectedExecutionException e){Arrays.fill(audio,0f);busy.set(false);}
        }
    }
    void close(){
        if(!closed.compareAndSet(false,true))return;
        enabled=false;
        // Decoder release waits for all queued work. Audio remains only in bounded, ephemeral memory.
        try{worker.execute(()->{if(recognizer!=null){recognizer.release();recognizer=null;}});}
        finally{worker.shutdown();}
    }
}