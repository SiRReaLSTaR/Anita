package com.white.anita;

import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.os.*;
import android.speech.*;
import android.speech.tts.*;
import java.util.*;

final class AnitaVoice {
    interface Listener {
        void state(String state);
        void transcript(String text);
        void problem(String message);
        void systemFallback();
    }
    private static final Locale TURKISH=Locale.forLanguageTag("tr-TR");
    private final Context activity;
    private final Listener ui;
    private final Handler main=new Handler(Looper.getMainLooper());
    private SpeechRecognizer recognizer;
    private Runnable busyRetry;
    private TextToSpeech tts;
    private Voice turkishVoice;
    private boolean ttsInitializing,closed,quietListening;
    private int recognitionGeneration, speechGeneration, engineGeneration;
    private String pendingSpeech, utterance;
    private final Runnable listenTimeout=this::onListenTimeout;
    private void onListenTimeout(){
        if(recognizer!=null){
            boolean quiet=quietListening;
            cancelListening();
            if(!quiet)ui.problem("Dinleme süresi doldu. Konuş’a tekrar dokun.");
        }
    }
    private final Runnable ttsTimeout=this::onTtsTimeout;
    private void onTtsTimeout(){
        if(ttsInitializing){
            stopSpeech(); resetEngine(); ui.problem("Android ses motoru hazır olmadı. Yanıt yazılı olarak duruyor.");
        }
    }

    AnitaVoice(Context activity,Listener ui){this.activity=activity;this.ui=ui;}

    static Intent recognizerIntent(){
        return new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE,TURKISH.toLanguageTag())
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,false)
            .putExtra(RecognizerIntent.EXTRA_PROMPT,"ANITA’ya Türkçe konuş");
    }

    boolean canListenOnDevice(){
        return Build.VERSION.SDK_INT>=31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(activity);
    }
    boolean isListening(){return recognizer!=null||busyRetry!=null;}
    boolean isSpeaking(){return pendingSpeech!=null||utterance!=null;}

    void listenOnDevice(){listen(true,false);}
    void listenOnDeviceQuiet(){listen(true,true);}
    void listen(boolean offline){listen(offline,false);}

    private void listen(boolean offline,boolean quiet){listen(offline,quiet,true);}
    private void listen(boolean offline,boolean quiet,boolean mayRetryBusy){
        if(closed||isListening())return;
        stopSpeech();
        quietListening=quiet;
        final int ticket=++recognitionGeneration;
        try{
            recognizer=offline ? SpeechRecognizer.createOnDeviceSpeechRecognizer(activity) : SpeechRecognizer.createSpeechRecognizer(activity);
            recognizer.setRecognitionListener(new RecognitionListener(){
                @Override public void onReadyForSpeech(Bundle b){if(ticket==recognitionGeneration)ui.state("listening");}
                @Override public void onBeginningOfSpeech(){}
                @Override public void onRmsChanged(float rms){}
                @Override public void onBufferReceived(byte[] b){}
                @Override public void onEndOfSpeech(){if(ticket==recognitionGeneration)ui.state("processing");}
                @Override public void onPartialResults(Bundle b){}
                @Override public void onEvent(int event,Bundle b){}
                @Override public void onResults(Bundle b){
                    if(ticket!=recognitionGeneration)return;
                    ArrayList<String> matches=b==null?null:b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    finishListening(false);
                    if(quiet&&(matches==null||matches.isEmpty()||matches.get(0)==null||matches.get(0).trim().isEmpty()))return;
                    reportText(matches);
                }
                @Override public void onError(int error){
                    if(ticket!=recognitionGeneration)return;
                    if(error==SpeechRecognizer.ERROR_RECOGNIZER_BUSY&&mayRetryBusy){
                        busyRetry=()->{busyRetry=null;listen(offline,quiet,false);};
                        finishListening(true);
                        if(busyRetry!=null){ui.state("starting");main.postDelayed(busyRetry,MicHandoff.RETRY_BUSY_MS);}
                        return;
                    }
                    finishListening(false);
                    if(quiet)return;
                    if(error==SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED||
                       error==SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE||
                       error==SpeechRecognizer.ERROR_CLIENT){
                        ui.systemFallback();
                    }else if(error==SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS){
                        ui.problem("Mikrofon izni yok. İstersen uygulama izinlerinden aç.");
                    }else if(error==SpeechRecognizer.ERROR_RECOGNIZER_BUSY){
                        ui.problem("Mikrofon meşgul kaldı. Tül’e yeniden dokun.");
                    }else if(error==SpeechRecognizer.ERROR_NO_MATCH||error==SpeechRecognizer.ERROR_SPEECH_TIMEOUT){
                        ui.problem("Söylemek istediğini anlayamadım. Bir daha dener misin?");
                    }else{
                        ui.problem("Android konuşmayı tanıyamadı ("+error+"). Tekrar deneyebilir veya yazabilirsin.");
                    }
                }
            });
            ui.state("starting");
            recognizer.startListening(recognizerIntent().putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,offline));
            main.postDelayed(listenTimeout,quiet?7200:16000);
        }catch(RuntimeException ex){
            finishListening(true);
            if(!quiet)ui.systemFallback();
        }
    }

    void reportText(List<String> matches){
        if(closed)return;
        if(matches==null||matches.isEmpty()||matches.get(0)==null||matches.get(0).trim().isEmpty()){
            ui.problem("Konuşma metne dönüşmedi. Tekrar deneyebilir veya yazabilirsin.");return;
        }
        String text=matches.get(0).trim();
        if(text.length()>400){ui.problem("Bir turda en fazla 400 karakter gönderebilirsin. Daha kısa konuşmayı dene.");return;}
        ui.transcript(text);
    }

    void cancelListening(){
        Runnable waiting=busyRetry;
        if(waiting!=null){main.removeCallbacks(waiting);busyRetry=null;}
        if(recognizer!=null)finishListening(true);
        else if(waiting!=null&&!closed)ui.state("idle");
    }
    private void finishListening(boolean cancel){
        recognitionGeneration++;
        quietListening=false;
        main.removeCallbacks(listenTimeout);
        SpeechRecognizer active=recognizer;recognizer=null;
        if(active!=null){
            if(cancel)try{active.cancel();}catch(RuntimeException ignored){}
            try{active.destroy();}catch(RuntimeException ignored){}
        }
        if(!closed)ui.state("idle");
    }

    void speak(String text){
        if(closed||text==null||text.trim().isEmpty())return;
        stopSpeech();
        pendingSpeech=text;
        ui.state("preparing");
        if(ttsInitializing)return;
        if(tts!=null&&turkishVoice!=null){speakPending();return;}
        ttsInitializing=true;
        int ticket=++engineGeneration;
        try{
            tts=new TextToSpeech(activity.getApplicationContext(),status->main.post(()->onEngineReady(status,ticket)));
            main.postDelayed(ttsTimeout,8000);
        }catch(RuntimeException ex){
            engineFailed("Android ses motoru başlatılamadı. Yanıt yazılı olarak duruyor.");
        }
    }
    private void onEngineReady(int status,int ticket){
        if(closed||ticket!=engineGeneration)return;
        main.removeCallbacks(ttsTimeout);ttsInitializing=false;
        try{
            if(tts==null||status!=TextToSpeech.SUCCESS)throw new IllegalStateException();
            tts.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
            Set<Voice> voices=tts.getVoices();
            if(voices!=null)for(Voice v:voices){
                if(!"tr".equals(v.getLocale().getLanguage())||v.isNetworkConnectionRequired())continue;
                if(v.getFeatures()!=null&&v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))continue;
                if(turkishVoice==null||
                   (v.getLocale().equals(TURKISH)&&!turkishVoice.getLocale().equals(TURKISH))||
                   (v.getLocale().equals(turkishVoice.getLocale())&&v.getQuality()>turkishVoice.getQuality())){
                    turkishVoice=v;
                }
            }
            if(turkishVoice==null||tts.setVoice(turkishVoice)!=TextToSpeech.SUCCESS){
                engineFailed("Çevrimdışı Türkçe ses bulunamadı. Android metin okuma ayarlarından Türkçe sesi indir. Yanıt yazılı olarak duruyor.");return;
            }
            tts.setSpeechRate(.94f);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){
                @Override public void onStart(String id){main.post(()->{if(id.equals(utterance)&&!closed)ui.state("speaking");});}
                @Override public void onDone(String id){main.post(()->finishSpeech(id,false));}
                @Override public void onError(String id){main.post(()->finishSpeech(id,true));}
                @Override public void onStop(String id,boolean interrupted){main.post(()->finishSpeech(id,false));}
            });
            speakPending();
        }catch(RuntimeException ex){
            engineFailed("Android ses motoru yanıtı okuyamadı. Yanıt yazılı olarak duruyor.");
        }
    }
    private void speakPending(){
        if(pendingSpeech==null||closed)return;
        String text=pendingSpeech;
        pendingSpeech=null;
        int limit=TextToSpeech.getMaxSpeechInputLength();
        if(text.length()>limit){
            int cut=Character.isHighSurrogate(text.charAt(limit-1))?limit-1:limit;
            text=text.substring(0,cut);
            ui.problem("Uzun yanıtın başlangıcı seslendiriliyor; tamamı sohbette yazılı.");
        }
        String id="anita-voice-"+(++speechGeneration);
        utterance=id;
        if(tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,id)==TextToSpeech.ERROR)finishSpeech(id,true);
    }
    private void finishSpeech(String id,boolean error){
        if(!id.equals(utterance)||closed)return;
        utterance=null;
        ui.state("idle");
        if(error)ui.problem("Yanıt seslendirilemedi. Sohbetten okuyabilirsin.");
    }
    private void engineFailed(String message){
        boolean wasSpeaking=isSpeaking();
        stopSpeech();resetEngine();
        if(!closed&&wasSpeaking)ui.problem(message);
    }
    private void resetEngine(){
        engineGeneration++;ttsInitializing=false;turkishVoice=null;
        main.removeCallbacks(ttsTimeout);
        if(tts!=null){tts.shutdown();tts=null;}
    }
    void stopSpeech(){
        boolean wasSpeaking=isSpeaking();
        pendingSpeech=null;utterance=null;
        if(wasSpeaking&&tts!=null)tts.stop();
        if(wasSpeaking&&!closed)ui.state("idle");
    }
    void close(){
        closed=true;main.removeCallbacksAndMessages(null);
        cancelListening();stopSpeech();resetEngine();
    }
}
