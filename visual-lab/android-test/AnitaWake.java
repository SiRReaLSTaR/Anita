package com.white.anita;

import android.content.Context;
import android.os.*;
import android.speech.*;
import java.util.List;

final class AnitaWake implements AutoCloseable {
    interface Client {
        boolean eligible();
        void awake(String command);
        void stopped(String reason);
    }

    private static final long SESSION_MS=30L*60L*1000L;
    private static final long LISTEN_MS=14000L;
    private final Context context;
    private final Client client;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final Runnable next=this::start;
    private final Runnable cap=()->stopWith("“Anita” dinleme süresi doldu. Dokunarak konuşma açık.");
    private final Runnable limit=()->{
        if(this.recognizer!=null){release();schedule(900);}
    };
    private SpeechRecognizer recognizer;
    private boolean enabled,closed;
    private int version,errors;

    AnitaWake(Context context,Client client){
        this.context=context;this.client=client;
        enabled=true;
        main.postDelayed(cap,SESSION_MS);
    }

    boolean enabled(){return enabled&&!closed;}
    void arm(){schedule(800);}
    void pause(){main.removeCallbacks(next);release();}
    private void schedule(long delay){
        if(enabled()&&recognizer==null&&client.eligible()&&!main.hasCallbacks(next))
            main.postDelayed(next,delay);
    }

    private void start(){
        if(!enabled()||recognizer!=null||!client.eligible())return;
        if(Build.VERSION.SDK_INT<31||!SpeechRecognizer.isOnDeviceRecognitionAvailable(context)){
            stopWith("Cihaz içi Türkçe tanıma bulunamadı. Tül’e dokunarak konuşabilirsin.");
            return;
        }
        int call=++version;
        try{
            recognizer=SpeechRecognizer.createOnDeviceSpeechRecognizer(context);
            recognizer.setRecognitionListener(new RecognitionListener(){
                @Override public void onReadyForSpeech(Bundle b){}
                @Override public void onBeginningOfSpeech(){}
                @Override public void onRmsChanged(float rms){}
                @Override public void onBufferReceived(byte[] data){}
                @Override public void onEndOfSpeech(){}
                @Override public void onPartialResults(Bundle b){}
                @Override public void onEvent(int type,Bundle b){}
                @Override public void onResults(Bundle values){
                    if(version!=call)return;
                    List<String> matches=values==null?null:values.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    String command=matches==null||matches.isEmpty()?null:WakeWords.command(matches.get(0));
                    release();errors=0;
                    if(command!=null&&enabled()&&client.eligible())client.awake(command);
                    else schedule(800);
                }
                @Override public void onError(int error){
                    if(version!=call)return;
                    release();
                    if(error==SpeechRecognizer.ERROR_SPEECH_TIMEOUT||error==SpeechRecognizer.ERROR_NO_MATCH){
                        errors=0;schedule(800);return;
                    }
                    if(error==SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS||
                        error==SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE||
                        error==SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED){
                        stopWith("“Anita” için cihaz içi Türkçe tanıma çalışmadı. Dokunarak konuşabilirsin.");return;
                    }
                    retry();
                }
            });
            recognizer.startListening(AnitaVoice.recognizerIntent());
            main.postDelayed(limit,LISTEN_MS);
        }catch(RuntimeException e){release();retry();}
    }

    private void retry(){
        errors++;
        if(errors>=4)stopWith("Android “Anita” dinlemesini durdurdu. Tül’e dokunarak konuşabilirsin.");
        else schedule(750L*(1<<errors));
    }
    private void release(){
        version++;
        main.removeCallbacks(limit);
        SpeechRecognizer old=recognizer;recognizer=null;
        if(old!=null){
            try{old.cancel();}catch(RuntimeException ignored){}
            try{old.destroy();}catch(RuntimeException ignored){}
        }
    }
    private void stopWith(String reason){
        if(!enabled())return;
        enabled=false;pause();main.removeCallbacks(cap);client.stopped(reason);
    }
    @Override public void close(){
        closed=true;enabled=false;pause();main.removeCallbacks(cap);
    }
}
