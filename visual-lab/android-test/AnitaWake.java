package com.white.anita;

import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import com.k2fsa.sherpa.onnx.*;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Separate on-device phoneme detector. Owns AudioRecord only while armed. */
final class AnitaWake {
    interface Listener {void started(int token);void detected(int token);void stopped(int token);void failed(int token);}
    private static final class Session {final int id;boolean cancelled,owns,ack;Session(int id){this.id=id;}}
    private final Context context;
    private final Listener listener;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final Object lock=new Object();
    private Session active;
    private boolean closed;
    // accessed only by worker
    private OfflineRecognizer recognizer;
    AnitaWake(Context c,Listener l){context=c.getApplicationContext();listener=l;}
    void arm(int id){
        Session s=new Session(id);
        synchronized(lock){if(closed){return;}if(active!=null){listener.failed(id);return;}active=s;}
        worker.execute(()->run(s));
    }
    void disarm(int id){
        synchronized(lock){
            Session s=active;
            if(s==null||s.id!=id){main.post(()->listener.stopped(id));return;}
            s.cancelled=true;
            if(!s.owns){ack(s);}
        }
    }
    private void ack(Session s){
        if(s.ack)return;s.ack=true;
        if(active==s)active=null;
        main.post(()->listener.stopped(s.id));
    }
    private boolean cancelled(Session s){synchronized(lock){return s.cancelled||closed||active!=s;}}
    private void load(){
        if(recognizer!=null)return;
        OfflineRecognizerConfig cfg=new OfflineRecognizerConfig();
        FeatureConfig f=new FeatureConfig();f.setSampleRate(16000);f.setFeatureDim(80);
        cfg.setFeatConfig(f);
        OfflineModelConfig model=cfg.getModelConfig();
        model.getZipformerCtc().setModel("wake/model.int8.onnx");
        model.setTokens("wake/tokens.txt");model.setNumThreads(2);model.setDebug(false);model.setProvider("cpu");
        cfg.setDecodingMethod("greedy_search");
        recognizer=new OfflineRecognizer(context.getAssets(),cfg);
    }
    private void run(Session s){
        AudioRecord rec=null;
        WakeSegment segment=new WakeSegment();
        short[] frame=new short[WakeSegment.FRAME];
        boolean failure=false;
        try{
            if(cancelled(s))return;
            load();
            synchronized(lock){
                if(cancelled(s))return;
                // The ownership flag precedes creation; stop ack must wait until release.
                s.owns=true;
            }
            int min=AudioRecord.getMinBufferSize(16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
            if(min<=0)throw new IllegalStateException();
            rec=new AudioRecord.Builder().setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
                .setAudioFormat(new AudioFormat.Builder().setSampleRate(16000).setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_IN_MONO).build())
                .setBufferSizeInBytes(Math.max(min,WakeSegment.FRAME*2*16)).build();
            if(rec.getState()!=AudioRecord.STATE_INITIALIZED)throw new IllegalStateException();
            if(cancelled(s))return;
            rec.startRecording();
            if(rec.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IllegalStateException();
            main.post(()->{if(!cancelled(s))listener.started(s.id);});
            int at=0;
            while(!cancelled(s)){
                int n=rec.read(frame,at,frame.length-at,AudioRecord.READ_BLOCKING);
                if(n<0)throw new IllegalStateException();
                if(n==0)continue;
                at+=n;if(at<frame.length)continue;at=0;
                float[] candidate=segment.accept(frame);
                if(candidate==null)continue;
                boolean hit=false;
                OfflineStream stream=null;
                try{
                    if(cancelled(s))break;
                    stream=recognizer.createStream();stream.acceptWaveform(candidate,16000);
                    recognizer.decode(stream);
                    hit=WakeSegment.exactName(recognizer.getResult(stream).getText());
                }finally{
                    if(stream!=null)stream.release();
                    Arrays.fill(candidate,0f);
                }
                if(hit&&!cancelled(s)){
                    // Stop recording first, then notify detection. Gate requests stop and receives ack.
                    main.post(()->{if(!cancelled(s))listener.detected(s.id);});
                    // wait for gate's disarm; no more capture; finally releases immediately.
                    break;
                }
            }
        }catch(RuntimeException|LinkageError e){failure=!cancelled(s);}
        finally{
            if(rec!=null){try{if(rec.getRecordingState()==AudioRecord.RECORDSTATE_RECORDING)rec.stop();}catch(RuntimeException ignored){}
                try{rec.release();}catch(RuntimeException ignored){}}
            Arrays.fill(frame,(short)0);segment.reset();
            final boolean failed=failure;
            synchronized(lock){
                s.owns=false;
                if(s.cancelled||closed){ack(s);}
                else if(failed)main.post(()->{if(!cancelled(s))listener.failed(s.id);});
                // If detected, keep the session until the main-thread gate requests stop.
            }
        }
    }
    void close(){
        synchronized(lock){if(closed)return;closed=true;if(active!=null){active.cancelled=true;if(!active.owns)ack(active);}}
        worker.execute(()->{if(recognizer!=null){recognizer.release();recognizer=null;}});
        worker.shutdown();
    }
}
