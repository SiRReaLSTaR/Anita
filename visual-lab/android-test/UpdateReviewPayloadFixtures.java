package com.white.anita;
import org.json.JSONObject;

public final class UpdateReviewPayloadFixtures {
 public static void main(String[] args) throws Exception {
  // Validate the serialized request, not the server or a mocked builder.
  String evidence="Synthetic test evidence: class Sample {}";
  JSONObject request=new JSONObject(UpdateReview.body(evidence).toString());
  if(request.has("thinkingConfig"))throw new AssertionError("Gemini REST does not allow root-level thinkingConfig");
  JSONObject config=request.getJSONObject("generationConfig");
  if(!"minimal".equals(config.getJSONObject("thinkingConfig").getString("thinkingLevel")))throw new AssertionError("Expected thinking level inside generationConfig");
  if(config.getInt("maxOutputTokens")!=1400)throw new AssertionError("Output budget changed");
  if(!evidence.equals(request.getJSONArray("contents").getJSONObject(0).getJSONArray("parts").getJSONObject(0).getString("text")))throw new AssertionError("Evidence was altered");
  if(request.has("tools"))throw new AssertionError("Review must not offer tools");
  System.out.println("5 review payload assertions passed");
 }
}
