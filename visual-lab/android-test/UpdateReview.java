package com.white.anita;

import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.charset.*;
import javax.net.ssl.HttpsURLConnection;
import java.util.*;
import org.json.*;

/** Explicit, public, read-only repo review. No GitHub credential or write method exists. */
final class UpdateReview {
 static final class Report {
  final String card,speech;
  Report(String card,String speech){this.card=card;this.speech=speech;}
 }
 static final class ReviewException extends IOException {
  ReviewException(String message){super(message);}
 }
 static Report run(UpdateReviewSpec.Scope scope,GeminiChat.Model model,String apiKey) throws Exception {
  String sha=UpdateBuildSource.SHA;
  if(!UpdateReviewSpec.validSha(sha))throw new ReviewException("Bu APK'nın kaynak sürümü doğrulanamıyor. İmzalı sürümü kur.");
  if(apiKey==null||apiKey.isEmpty())throw new ReviewException("Gemini anahtarın ANITA'da kayıtlı değil.");
  Map<String,String> sources=new LinkedHashMap<>();
  long deadline=System.nanoTime()+35000000000L;int total=0;
  for(String name:UpdateReviewSpec.files(scope)){
   try{
    byte[] bytes=get(UpdateReviewSpec.url(sha,name),deadline);
    total+=bytes.length;if(total>UpdateReviewSpec.MAX_TOTAL)throw new IOException("size");
    sources.put(name,StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString());
   }catch(IOException e){throw new ReviewException("GitHub kaynak dosyası okunamadı: "+name+". Bağlantını kontrol et; eksik kodla öneri uydurmayacağım.");}
  }
  String payload=UpdateReviewSpec.evidence(sha,scope,sources);
  GeminiChat.Reply reply=GeminiChat.post(model,apiKey,body(payload));
  String answer=reply.text.trim();
  if(answer.isEmpty())throw new ReviewException("Gemini inceleme sonucu vermedi.");
  if(answer.length()>12000)throw new ReviewException("İnceleme yanıtı çok uzun; daha dar bir alan seç.");
  String speech=answer;
  if(speech.length()>1400){int stop=speech.lastIndexOf(' ',1400);speech=speech.substring(0,stop>1000?stop:1400)+" Devamı güncelleme kartında.";}
  return new Report(UpdateReviewSpec.header(sha,scope)+answer,"Kaynak kodları okudum. Bunlar test edilmemiş geliştirme önerilerim. "+speech);
 }
 static JSONObject body(String evidence)throws JSONException{
  return new JSONObject()
   .put("systemInstruction",new JSONObject().put("parts",new JSONArray().put(new JSONObject().put("text",UpdateReviewSpec.RULES))))
   .put("contents",new JSONArray().put(GeminiChat.turn("user",evidence)))
   .put("generationConfig",new JSONObject().put("maxOutputTokens",1400)
    .put("thinkingConfig",new JSONObject().put("thinkingLevel","minimal")));
 }
 private static byte[] get(String address,long deadline)throws IOException{
  if(System.nanoTime()>deadline||Thread.currentThread().isInterrupted())throw new IOException("timeout");
  HttpsURLConnection c=(HttpsURLConnection)new URL(address).openConnection();
  try{
   c.setRequestMethod("GET");c.setInstanceFollowRedirects(false);c.setConnectTimeout(7000);c.setReadTimeout(7000);
   c.setRequestProperty("Accept","text/plain");c.setRequestProperty("User-Agent","ANITA-ReadOnly-Review/0.4.67");c.setUseCaches(false);
   if(c.getResponseCode()!=200||c.getContentLengthLong()>UpdateReviewSpec.MAX_FILE)throw new IOException("source unavailable");
   try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
    byte[] buf=new byte[4096];int count;
    while((count=in.read(buf))!=-1){
     if(out.size()+count>UpdateReviewSpec.MAX_FILE||System.nanoTime()>deadline||Thread.currentThread().isInterrupted())throw new IOException("source limit");
     out.write(buf,0,count);
    }
    if(out.size()==0)throw new IOException("empty source");return out.toByteArray();
   }
  }finally{c.disconnect();}
 }
}
