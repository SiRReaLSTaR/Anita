package com.white.anita;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import java.io.ByteArrayOutputStream;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import okhttp3.*;
import okio.ByteString;
import org.json.*;

/** Explicit, one-turn voice audition on the same native Live API. No microphone or personal context. */
final class VoicePreview implements AutoCloseable {
 interface Listener {void status(String text);void ended(String text);}
 static final int MAX_BYTES=24_000*2*25, TIMEOUT_MS=40_000;
 private final Handler main=new Handler(Looper.getMainLooper());
 private final AtomicBoolean closed=new AtomicBoolean(), received=new AtomicBoolean();
 private final OkHttpClient client=new OkHttpClient.Builder().connectTimeout(12,TimeUnit.SECONDS).readTimeout(20,TimeUnit.SECONDS).build();
 private final ByteArrayOutputStream audio=new ByteArrayOutputStream();
 private final Listener listener;
 private final String model,voice;
 private volatile WebSocket socket;
 private AudioTrack track;
 private final Runnable timeout=()->finish("Ses denemesi zaman aşımına uğradı.");
 VoicePreview(String model,String voice,Listener listener){this.model=GeminiLive.savedModel(model);this.voice=LiveVoices.name(voice);this.listener=listener;}
 void start(String key){
  if(closed.get())return;
  try{
   listener.status("Gerçek Live ses örneği hazırlanıyor…");
   Request request=new Request.Builder().url(GeminiLive.ENDPOINT).header("x-goog-api-key",key).build();
   socket=client.newWebSocket(request,new WebSocketListener(){
    @Override public void onOpen(WebSocket ws,Response r){
     try{if(closed.get()||!ws.send(LiveVoices.previewSetup(model,voice).toString()))finish("Ses denemesi başlatılamadı.");}catch(Exception e){finish("Ses denemesi başlatılamadı.");}
    }
    @Override public void onMessage(WebSocket ws,String raw){receive(ws,raw);}
    @Override public void onMessage(WebSocket ws,ByteString raw){receive(ws,raw.utf8());}
    @Override public void onFailure(WebSocket ws,Throwable t,Response r){if(!received.get())finish("Ses örneği alınamadı; model erişimini, kotayı ve bağlantıyı kontrol et.");}
    @Override public void onClosed(WebSocket ws,int code,String reason){if(!received.get())finish("Live ses örneği tamamlanamadı. "+GeminiLive.errorKind(reason)+".");}
   });
   main.postDelayed(timeout,TIMEOUT_MS);
  }catch(Exception e){finish("Ses denemesi başlatılamadı.");}
 }
 private void receive(WebSocket ws,String raw){
  if(closed.get()||received.get())return;
  if(raw.length()>1_500_000){finish("Ses örneği çok büyük.");return;}
  try{
   JSONObject message=new JSONObject(raw);
   if(message.has("error")){JSONObject err=message.optJSONObject("error");finish("Ses örneği alınamadı: "+GeminiLive.errorKind(err==null?"":err.optString("message"))+".");return;}
   if(message.has("setupComplete")){
    if(!ws.send(new JSONObject().put("realtimeInput",new JSONObject().put("text","Yalnızca şu örnek cümleyi aynen seslendir: "+LiveVoices.SAMPLE)).toString()))finish("Ses deneme isteği gönderilemedi.");
    return;
   }
   JSONObject content=message.optJSONObject("serverContent");
   if(content==null)return;
   JSONObject turn=content.optJSONObject("modelTurn");
   JSONArray parts=turn==null?null:turn.optJSONArray("parts");
   if(parts!=null)for(int i=0;i<parts.length();i++){
    JSONObject p=parts.optJSONObject(i);
    JSONObject data=p==null?null:p.optJSONObject("inlineData");
    if(data==null||!data.optString("mimeType").startsWith("audio/pcm"))continue;
    byte[] bytes=Base64.decode(data.getString("data"),Base64.DEFAULT);
    if(bytes.length>MAX_BYTES-audio.size()){finish("Ses örneği süre sınırını aştı.");return;}
    audio.write(bytes,0,bytes.length);
   }
   if(content.optBoolean("turnComplete")&&received.compareAndSet(false,true)){
    byte[] pcm=audio.toByteArray();
    ws.close(1000,"");
    main.post(()->play(pcm));
   }
  }catch(Exception e){finish("Ses örneği okunamadı.");}
 }
 private void play(byte[] pcm){
  if(closed.get())return;
  if(pcm.length<2||(pcm.length&1)!=0){finish("Google dinlenebilir bir ses örneği döndürmedi.");return;}
  try{
   main.removeCallbacks(timeout);
   track=new AudioTrack.Builder()
    .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
    .setAudioFormat(new AudioFormat.Builder().setSampleRate(24000).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
    .setBufferSizeInBytes(pcm.length).setTransferMode(AudioTrack.MODE_STATIC).build();
   if(track.getState()==AudioTrack.STATE_UNINITIALIZED||track.write(pcm,0,pcm.length)!=pcm.length)throw new IllegalStateException();
   track.setPlaybackPositionUpdateListener(new AudioTrack.OnPlaybackPositionUpdateListener(){
    @Override public void onMarkerReached(AudioTrack t){finish("Ses örneği tamamlandı.");}
    @Override public void onPeriodicNotification(AudioTrack t){}
   },main);
   track.setNotificationMarkerPosition(pcm.length/2);
   listener.status("Ses örneği çalıyor · "+LiveVoices.label(voice));
   track.play();
   main.postDelayed(timeout,pcm.length/48+3000);
  }catch(Exception e){finish("Ses örneği oynatılamadı.");}
 }
 private void finish(String text){
  if(!closed.compareAndSet(false,true))return;
  main.post(()->{
   main.removeCallbacks(timeout);
   WebSocket ws=socket;socket=null;if(ws!=null)ws.cancel();
   if(track!=null){try{track.stop();}catch(Exception ignored){}track.release();track=null;}
   client.dispatcher().executorService().shutdown();client.connectionPool().evictAll();
   listener.ended(text);
  });
 }
 @Override public void close(){finish("Ses denemesi durduruldu.");}
}
