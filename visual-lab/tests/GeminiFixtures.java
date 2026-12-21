package com.white.anita;
import org.json.*;
public final class GeminiFixtures {
 static void yes(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
  yes(GeminiChat.Model.saved(null)==GeminiChat.Model.FLASH_LITE_31);
  yes(GeminiChat.Model.saved("unexpected-model")==GeminiChat.Model.FLASH_LITE_31);
  yes(GeminiChat.Model.saved("gemini-3.5-flash-lite")==GeminiChat.Model.FLASH_LITE_35);
  yes(GeminiChat.Model.FLASH_LITE_35.endpoint().equals("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"));
  JSONArray history=new JSONArray();
  for(int i=0;i<10;i++)history.put(GeminiChat.turn(i%2==0?"user":"model","item-"+i));
  JSONObject request=GeminiChat.body(history,"Merhaba Tül");
  JSONArray content=request.getJSONArray("contents");
  yes(content.length()==9);
  yes(content.getJSONObject(0).getJSONArray("parts").getJSONObject(0).getString("text").equals("item-2"));
  yes(content.getJSONObject(8).getJSONArray("parts").getJSONObject(0).getString("text").equals("Merhaba Tül"));
  yes(request.getJSONObject("generationConfig").getInt("maxOutputTokens")==700&&!request.has("tools"));
  JSONObject fixture=new JSONObject("{\"candidates\":[{\"content\":{\"parts\":[{\"thought\":true,\"text\":\"hidden\"},{\"text\":\"Merhaba ortak.\"}]}}]}");
  yes(GeminiChat.answer(fixture).text.equals("Merhaba ortak."));
  try{GeminiChat.answer(new JSONObject("{\"promptFeedback\":{\"blockReason\":\"SAFETY\"}}"));throw new AssertionError();}
  catch(GeminiChat.ChatException expected){yes(expected.getMessage().contains("yanıt veremedi"));}
  try{GeminiChat.answer(new JSONObject("{}"));throw new AssertionError();}
  catch(GeminiChat.ChatException expected){yes(expected.getMessage().contains("metin döndürmedi"));}
  JSONObject replay=new JSONObject("{\"candidates\":[{\"content\":{\"role\":\"model\",\"parts\":[{\"text\":\"Yanıt\",\"thoughtSignature\":\"fixture-signature\"}]}}]}");
  yes(GeminiChat.answer(replay).modelTurn.getJSONArray("parts").getJSONObject(0).getString("thoughtSignature").equals("fixture-signature"));
  yes(GeminiChat.mayRetry(503)&&GeminiChat.mayRetry(500)&&!GeminiChat.mayRetry(401)&&!GeminiChat.mayRetry(404));
  yes(GeminiChat.statusMessage(429).contains("kota"));yes(GeminiChat.statusMessage(401).contains("erişimi"));
  System.out.println("PASS: bounded multi-turn payload, text-only parsing, thought filtering, safety, empty, quota, denied");
 }
}
