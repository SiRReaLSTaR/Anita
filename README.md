# ANITA

**ANITA By WHİTE AI**

Advanced Neural Intelligence & Task Assistant.

## Status
0.4.6 personal Android test build. Tül’s offline simulation remains available. Optional Gemini text chat sends typed messages only when explicitly enabled; it does not provide web search or device actions. In Android, with Gemini enabled tap Konuş for one Turkish turn: recognition becomes text sent to Gemini and replies are read by the locally installed Turkish Android voice. This is turn-based, not Gemini Live. Gemini Live is a separate opt-in mode: it works only while Gemini is on, streams microphone audio to Google while active, and stops after 60 seconds of silence (floating mode pauses). The Gemini on/off choice is remembered. If device recognition is unavailable, the system recognizer is offered with a separate privacy notice. Honor Pad 10 testing on 0.4.1 confirmed smiling, sadness and a one-eye wink.

Source: `visual-lab/`. Android build: `visual-lab/android-test/build.sh`. Original license retained in `visual-lab/LICENSE.txt`.

On Android tap **Gemini kapalı · Ayarla** and enter a Gemini API key from a project without billing. Use Gemini settings → Model seç to choose 3.1 Flash-Lite or 3.5 Flash-Lite. The selection does not send a message and there is no automatic switch. Switching models resets the shared conversation context. The key is encrypted in Android private storage and never sent to the page. Physical microphone, system recognizer and Turkish playback in 0.4.6 need tablet testing.

See CHANGELOG.md, MIGRATION.md, and `visual-lab/android-test/README.md` for test signing.
