# ANITA changelog

## 0.4.6 (development)
- Add explicit Turkish push-to-talk and Android Turkish speech output to Gemini Android chat without changing the text or offline prototype behavior.
- Prefer Android on-device recognition. Offer the system activity separately when needed; only transcript text is submitted to Gemini.
- Use only installed offline Turkish TTS voices, and return a readable error if no such voice is available. Stop local listening and output when the app leaves foreground.
- Keep the same app identity and test signer; increase version code to 10. No Gemini Live, continuous microphone, or new paid service.

## 0.4.5 (development)
- Allow manual selection between Gemini 3.1 Flash-Lite and Gemini 3.5 Flash-Lite using the same user-provided key.
- Display the selected model and an in-progress indicator. Increase the provider idle read timeout to 55 seconds.
- Preserve opt-in text-only behavior, and start a fresh model context on an explicit model change. Never retry or switch models automatically.
- Keep the signed update path and unchanged Tül animation. The device’s availability of each Gemini model must be tested live.

## 0.4.4 (development)
- Keep the original Gemini model turn, including continuation metadata, in recent chat history without displaying hidden thoughts.
- Show HTTP status on provider errors and allow a manual retry without adding a duplicate user bubble or changing models.
- Test artifact uses the existing signing key and version code 8. The owner’s 0.4.3 screenshot showed one live response followed by a generic provider error; 0.4.4 needs a live follow-up test.


## 0.4.3 (development)
- Add opt-in Gemini 3.1 Flash-Lite text chat in Android with bounded recent turns, no automatic retry, provider or model fallback.
- Store the user's credential with Android Keystore-backed encryption and keep it out of the WebView. Keep the WebView itself offline.
- Preserve the Tül animation code and existing offline note/task simulation. No live voice, tools or persistent conversation.
- Use the product signature ANITA By WHİTE AI. Keep the existing dedicated test signer; bump Android version code to 7.
- Build and fixture tests do not replace a live Gemini call or physical tablet installation.

## 0.4.2 (development)
- Use ANITA for the product and WHİTE AI for the studio throughout the prototype UI.
- Require the existing, dedicated test signing key for Android builds; never create a replacement key implicitly.
- Keep application ID `com.white.anita`; move to version code 6. Prior temporary-key builds require a one-time reinstall.
- Leave Tül rendering, animations and sentiment behavior unchanged. This is not a production release.

## 0.4.1 (development)
- Deliberate wink closes one eye; idle blinks still close both.
- On Honor Pad 10, Mustafa confirmed smiling, sadness and manual wink.

## 0.4 Foundation (development, 2026-12-21)
- Restored original concept PNG with matching source SHA.
- Renamed runtime UI and Android package to ANITA / com.white.anita.
- Preserved character rendering and simulation behavior.
- Brand: WHİTE AI. Product: ANITA.
- APK build and device tests pending. AI not connected. Not approved for release.
