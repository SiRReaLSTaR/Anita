package com.white.anita;
import org.json.JSONObject;
public final class LiveVoicesFixtures {
 private static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] a)throws Exception{
  check(LiveVoices.name(null).equals(""),"unset default");
  check(LiveVoices.name("not-a-voice").equals(""),"invalid voice falls back");
  check(LiveVoices.name("Kore").equals("Kore"),"female voice");
  check(LiveVoices.name("Charon").equals("Charon"),"male voice");
  check(LiveVoices.labels().length==LiveVoices.NAMES.length,"labels");
  JSONObject base=new JSONObject().put("maxOutputTokens",8192);
  LiveVoices.configure(base,"");
  check(!base.has("speechConfig"),"default preserves old payload");
  LiveVoices.configure(base,"Charon");
  check(base.getJSONObject("speechConfig").getJSONObject("voiceConfig").getJSONObject("prebuiltVoiceConfig").getString("voiceName").equals("Charon"),"voice selected");
  check(base.getInt("maxOutputTokens")==8192,"existing config unchanged");
  JSONObject p=LiveVoices.previewSetup("gemini-4-live","Kore").getJSONObject("setup");
  check(p.getString("model").equals("models/gemini-4-live"),"same model");
  check(!p.has("tools")&&!p.has("inputAudioTranscription")&&!p.has("sessionResumption"),"preview no tools or input");
  check(p.getJSONObject("generationConfig").getInt("maxOutputTokens")<=256,"limited preview");
  System.out.println("LiveVoicesFixtures OK");
 }
}
