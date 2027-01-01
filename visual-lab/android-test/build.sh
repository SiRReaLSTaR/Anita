#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
if [[ "${ANITA_UNSIGNED:-0}" != "1" ]]; then
: "${ANITA_TEST_KEYSTORE:?Set ANITA_TEST_KEYSTORE to the existing ANITA test keystore}"
: "${ANITA_TEST_PASS_FILE:?Set ANITA_TEST_PASS_FILE to the private password file}"
for credential in "$ANITA_TEST_KEYSTORE" "$ANITA_TEST_PASS_FILE"; do
  case "$credential" in /*) ;; *) echo "Use absolute signing file paths." >&2; exit 2 ;; esac
  if [[ ! -f "$credential" || ! -r "$credential" ]]; then
    echo "Existing ANITA test signing files must be readable; no fallback key is generated." >&2
    exit 2
  fi
done
fi
(cd .. && python3 build.py)
B="$ANDROID_HOME/build-tools/35.0.0"
J="$ANDROID_HOME/platforms/android-35/android.jar"
OUT="${1:-$PWD/ANITA-Lab-0.4.70.apk}"
 : "${ANITA_WAKE_DEPS:?Set ANITA_WAKE_DEPS to verified wake engine dependency directory}"
 : "${ANITA_WAKE_MODEL:?Set ANITA_WAKE_MODEL to verified ZIPA model directory}"
echo "Checking pinned wake assets..."
printf '%s  %s\n' \
 "b1050081b14bb7a3a7e55a4d3ef01b5dcfabc453b4573a4fc019767191d5f4e0" "$ANITA_WAKE_DEPS/okhttp.jar" \
 "67543f0736fc422ae927ed0e504b98bc5e269fda0d3500579337cb713da28412" "$ANITA_WAKE_DEPS/okio.jar" \
 "0a8a733aeec4da28f0a22375606ee1c7d8b9c7125babd707a9a0d4e3a3975087" "$ANITA_WAKE_DEPS/sherpa.aar" \
 "858b902696da9cf585ab9d98ffc1c2712269828354dfe9107e3711b084a36468" "$ANITA_WAKE_DEPS/kotlin-stdlib-1.9.24.jar" \
 "d22fa851fccab37d19dd04f3adf40bbccd984cba66efffbe1d29c431ce24e61a" "$ANITA_WAKE_MODEL/model.int8.onnx" \
 "f8e042a0c9130532b22d03ec7cae2f75a23fbec70c450c31a8efb51787b2b8fe" "$ANITA_WAKE_MODEL/tokens.txt" | sha256sum -c -
D=$(mktemp -d)
trap 'rm -rf "$D"' EXIT
mkdir "$D"/{classes,assets}
SOURCE_SHA="${ANITA_SOURCE_SHA:-}"
if [[ -n "$SOURCE_SHA" && ! "$SOURCE_SHA" =~ ^[a-f0-9]{40}$ ]]; then echo "Invalid source SHA"; exit 4; fi
printf 'package com.white.anita; final class UpdateBuildSource { static final String SHA="%s"; }\n' "$SOURCE_SHA" > "$D/UpdateBuildSource.java"
cp ../{index.html,float.html,card.html,karargah.html,karargah-deck.webp,concept.png,tul-overlay.webp,tul-human.webp} fonts/*.ttf "$D/assets/"
mkdir -p "$D/assets/wake" "$D/lib/arm64-v8a" "$D/lib/armeabi-v7a"
cp "$ANITA_WAKE_MODEL/"{model.int8.onnx,tokens.txt} "$D/assets/wake/"
cp wake-licenses.txt sherpa-APACHE.txt onnxruntime-MIT.txt kotlin-APACHE.txt live-APACHE.txt live-dependencies.txt IBM-Plex-OFL.txt "$D/assets/wake/"
unzip -p "$ANITA_WAKE_DEPS/sherpa.aar" classes.jar > "$D/sherpa.jar"
for abi in arm64-v8a armeabi-v7a; do
 unzip -p "$ANITA_WAKE_DEPS/sherpa.aar" "jni/$abi/libsherpa-onnx-jni.so" > "$D/lib/$abi/libsherpa-onnx-jni.so"
done
cp "$ANITA_WAKE_DEPS/kotlin-stdlib-1.9.24.jar" "$D/kotlin.jar"
"$B/aapt2" compile --dir res -o "$D/res.zip"
MANIFEST=AndroidManifest.xml
EXTRA_LINK=()
if [[ "${ANITA_RELEASE:-0}" == "1" || "${ANITA_PREVIEW:-0}" == "1" ]]; then
    # Separate install for comparison; never replace the previously installed app.
    python3 - AndroidManifest.xml "$D/AndroidManifest.xml" "${ANITA_RELEASE:-0}" <<'PYMANIFEST'
from pathlib import Path
import sys
t=Path(sys.argv[1]).read_text()
new = "com.white.anita.release" if sys.argv[3] == "1" else "com.white.anita.preview"
t=t.replace('package="com.white.anita"', f'package="{new}"')
t=t.replace('android:label="ANITA Lab 0.4.70"', 'android:label="ANITA 0.4.70"' if sys.argv[3] == '1' else 'android:label="ANITA 0.4.70 Test"')
for name in ('Lab','AnitaScreen','AnitaFloat','ReminderReceiver','KarargahActivity'):
    t=t.replace('android:name=".'+name+'"', 'android:name="com.white.anita.'+name+'"')
Path(sys.argv[2]).write_text(t)
PYMANIFEST
    MANIFEST="$D/AndroidManifest.xml"
    EXTRA_LINK=(--custom-package com.white.anita)
fi
"$B/aapt2" link -I "$J" -A "$D/assets" --manifest "$MANIFEST" "${EXTRA_LINK[@]}" --java "$D" --min-sdk-version 26 --target-sdk-version 35 --version-code 74 --version-name 0.4.70 -o "$D/app.apk" "$D/res.zip"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -bootclasspath "$B/core-lambda-stubs.jar:$J" -classpath "$D/sherpa.jar:$D/kotlin.jar:$ANITA_WAKE_DEPS/okhttp.jar:$ANITA_WAKE_DEPS/okio.jar" -d "$D/classes" GeminiLive.java LiveVoices.java VoicePreview.java LiveLocalProbe.java LocalShortCommand.java LocalCommandCrosscheck.java LivePrompt.java PromptCard.java HoloCard.java FactData.java FactReply.java FactSpeech.java CardSlots.java SearchTurn.java SearchCard.java LiveModeCommand.java Memory.java CalendarCommand.java CalendarAccess.java ReminderCommand.java ReminderRecord.java ReminderAccess.java ReminderReceiver.java UpdateReviewSpec.java UpdateReview.java KarargahCommand.java KarargahLiveControl.java KarargahActivity.java "$D/UpdateBuildSource.java" NavigationCommand.java Persona.java PenBox.java PenView.java LocalReaction.java WakeHandoff.java WakeSegment.java AnitaWake.java Lab.java GeminiChat.java GeminiKeyStore.java AnitaVoice.java AnitaFloat.java FloatPosition.java VoiceCommand.java AppNames.java TabletActions.java ScreenCommand.java SystemCommand.java TabletSystem.java AnitaScreen.java LocalScreenshots.java "$D/com/white/anita/R.java"
"$B/d8" --min-api 26 --lib "$J" --output "$D" $(find "$D/classes" -name '*.class') "$D/sherpa.jar" "$D/kotlin.jar" "$ANITA_WAKE_DEPS/okhttp.jar" "$ANITA_WAKE_DEPS/okio.jar"
(cd "$D";zip -q app.apk classes*.dex;zip -qr app.apk lib)
"$B/zipalign" -f 4 "$D/app.apk" "$D/aligned.apk"
if [[ "${ANITA_UNSIGNED:-0}" == "1" ]]; then
 cp "$D/aligned.apk" "$OUT"; "$B/zipalign" -c 4 "$OUT"; exit 0
fi
"$B/apksigner" sign --ks "$ANITA_TEST_KEYSTORE" --ks-type PKCS12 --ks-key-alias anita-lab --ks-pass "file:$ANITA_TEST_PASS_FILE" --out "$OUT" "$D/aligned.apk"
"$B/apksigner" verify --verbose --print-certs "$OUT"
if [[ "${ANITA_RELEASE:-0}" == "1" ]]; then
 "$B/apksigner" verify --print-certs "$OUT" | grep -Fq '17a1d3aab745788bd51c8529cad25d328d663187b40a865d1547849e6babe2db' || { echo "Unexpected signing certificate" >&2; exit 3; }
fi
"$B/zipalign" -c 4 "$OUT"
