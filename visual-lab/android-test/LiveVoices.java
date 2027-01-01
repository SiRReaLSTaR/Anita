package com.white.anita;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

/** Locally persisted, allowlisted native Live voices. Empty means the provider's default. */
final class LiveVoices {
 static final String PREF="selected_live_voice";
 static final String[] NAMES={"","Kore","Despina","Leda","Aoede","Zephyr","Charon","Orus","Puck","Fenrir","Algieba"};
 private static final String[] LABELS={"Varsayılan · mevcut ses","Kore · kadın / net","Despina · kadın / akıcı","Leda · kadın / genç","Aoede · kadın / rahat","Zephyr · kadın / canlı","Charon · erkek / bilgilendirici","Orus · erkek / kararlı","Puck · erkek / enerjik","Fenrir · erkek / coşkulu","Algieba · erkek / yumuşak"};
 static final String SAMPLE="Merhaba, ben Anita. Zekâ, hız ve biraz da mizah. Tabii ki işin zor kısmını bana bırakabilirsin.";
 static String name(String raw){for(String n:NAMES)if(n.equals(raw))return n;return "";}
 static int index(String raw){String n=name(raw);for(int i=0;i<NAMES.length;i++)if(NAMES[i].equals(n))return i;return 0;}
 static String label(String raw){return LABELS[index(raw)];}
 static String[] labels(){return LABELS.clone();}
 static void configure(JSONObject generation,String raw)throws JSONException{
  String n=name(raw);
  if(!n.isEmpty())generation.put("speechConfig",new JSONObject().put("voiceConfig",new JSONObject().put("prebuiltVoiceConfig",new JSONObject().put("voiceName",n))));
 }
 static JSONObject previewSetup(String model,String voice)throws JSONException{
  JSONObject generation=new JSONObject().put("responseModalities",new JSONArray().put("AUDIO")).put("maxOutputTokens",256);
  configure(generation,voice);
  return new JSONObject().put("setup",new JSONObject().put("model","models/"+model)
   .put("generationConfig",generation)
   .put("systemInstruction",new JSONObject().put("parts",new JSONArray().put(new JSONObject().put("text","Türkçe ses denemesi. Kullanıcının verdiği örnek cümleyi aynen ve doğal biçimde seslendir. Başka söz ekleme.")))));
 }
}
