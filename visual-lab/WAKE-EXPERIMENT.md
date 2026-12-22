# ANITA 0.4.19 – optional on-device wake word

0.4.18 remains the confirmed tablet push-to-talk baseline. This release preserves
its manual command path when the new checkbox is not selected. No model/provider
or avatar changes. Wake is opt-in when enabling the floating avatar, ends with
the overlay/screen-off, and is suspended for command recognition or speech.

The wake detector reads bounded, short PCM speech segments with AudioRecord;
no raw audio file or transcript is stored or transmitted. ZIPA is used only
for phone recognition, and only the standalone phonetic sequence “anita”
activates command mode. The existing speech recognizer handles the command
after the wake recorder has released its microphone. It has a quiet 7.5s
follow-up window when activated this way. Manual recognition keeps its
original timeout and error handling. Android's SpeechRecognizer is not
repeatedly called to detect the wake word.

## Dependencies

Download the pinned files from the official release sources:

- sherpa-onnx `sherpa-onnx-static-link-onnxruntime-2.0.4.aar`:
  https://github.com/k2-fsa/sherpa-onnx/releases/tag/v2.0.4
- Kotlin standard library 1.9.24:
  https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/1.9.24/kotlin-stdlib-1.9.24.jar
- ZIPA model and tokens:
  https://github.com/k2-fsa/sherpa-onnx/releases/download/asr-models/sherpa-onnx-zipa-small-crctc-multi-lang-int8-2026-02-12.tar.bz2

Place the AAR under `sherpa.aar` and Kotlin jar under
`kotlin-stdlib-1.9.24.jar` in the directory provided as
ANITA_WAKE_DEPS. Set ANITA_WAKE_MODEL to the extracted model directory.
The build checks the exact SHA-256 of all model and dependency binaries.
The original signing credential remains outside Git. License notices are in
android-test/ and bundled in the APK.

## Verification, 2026-12-22

The pure Java gate exercised exclusive microphone ownership, stale callbacks,
manual tap priority, background/screen-off, timeout, and disabling wake.
The exact-name and speech segment fixtures exercised nonmatching phrases,
silence, overlong speech, and short sounds.

Lab audio testing: synthetic Turkish samples (tiny-voca-turkish, revision
857b4d0948d654a0f9d486d87d8c1c0a98ca8775, Apache-2.0), 2 voices, 3 speaking
speeds, 3 realistic pitch shifts, exact standalone name and similar words.
The actual Java speech segmentation followed by ZIPA accepted 52 of 54
clean name utterances and 0 of 324 negative samples. An additional noise
evaluation with a separate crop method accepted 94 of 108 clean/20 dB SNR
positive examples, with 0 of 324 clean negatives. These are synthetic lab
tests, not human recordings or a guarantee of device behavior. More
natural speech and TV/noise tests are required; this is an optional beta.
The older UI, app, screenshot, and Gemini fixtures still pass.

Honor Pad acceptance: install over 0.4.18 (same signing certificate); enable
Yüzen ANITA with the "Anita deyince dinle" checkbox. Wait for the one-time
ready message, say "Anita", wait for the green indicator, then give a
command. In silence the indicator should return to idle without error.
Tap recognition remains available, and restarting the overlay without the
checkbox switches to the previous manual mode. Actual on-device microphone
behavior and detection accuracy are not yet verified.
