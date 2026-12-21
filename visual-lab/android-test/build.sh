#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME to the Android SDK directory}"
: "${ANITA_TEST_KEYSTORE:?Set ANITA_TEST_KEYSTORE to the existing ANITA test keystore}"
: "${ANITA_TEST_PASS_FILE:?Set ANITA_TEST_PASS_FILE to the private password file}"
for credential in "$ANITA_TEST_KEYSTORE" "$ANITA_TEST_PASS_FILE"; do
  case "$credential" in /*) ;; *) echo "Use absolute signing file paths." >&2; exit 2 ;; esac
  if [[ ! -f "$credential" || ! -r "$credential" ]]; then
    echo "Existing ANITA test signing files must be readable; no fallback key is generated." >&2
    exit 2
  fi
done
(cd .. && python3 build.py)
B="$ANDROID_HOME/build-tools/35.0.0"
J="$ANDROID_HOME/platforms/android-35/android.jar"
OUT="${1:-$PWD/ANITA-Lab-0.4.17.apk}"
D=$(mktemp -d)
trap 'rm -rf "$D"' EXIT
mkdir "$D"/{classes,assets}
cp ../{index.html,float.html,concept.png,tul-overlay.webp} "$D/assets/"
"$B/aapt2" compile --dir res -o "$D/res.zip"
"$B/aapt2" link -I "$J" -A "$D/assets" --manifest AndroidManifest.xml --java "$D" --min-sdk-version 26 --target-sdk-version 35 --version-code 21 --version-name 0.4.17 -o "$D/app.apk" "$D/res.zip"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -bootclasspath "$B/core-lambda-stubs.jar:$J" -d "$D/classes" Lab.java GeminiChat.java GeminiKeyStore.java AnitaVoice.java AnitaFloat.java FloatPosition.java VoiceCommand.java AppNames.java TabletActions.java ScreenCommand.java AnitaScreen.java LocalScreenshots.java AnitaWake.java WakeWords.java MicHandoff.java "$D/com/white/anita/R.java"
"$B/d8" --min-api 26 --lib "$J" --output "$D" $(find "$D/classes" -name '*.class')
(cd "$D";zip -q app.apk classes.dex)
"$B/zipalign" -f 4 "$D/app.apk" "$D/aligned.apk"
"$B/apksigner" sign --ks "$ANITA_TEST_KEYSTORE" --ks-type PKCS12 --ks-key-alias anita-lab --ks-pass "file:$ANITA_TEST_PASS_FILE" --out "$OUT" "$D/aligned.apk"
"$B/apksigner" verify --verbose --print-certs "$OUT"
"$B/zipalign" -c 4 "$OUT"
