#!/bin/bash
set -e
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/sdk/android}}"
BT="$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)"
PD="$SDK/platforms/android-34"; [ -d "$PD" ] || PD="$(ls -d "$SDK"/platforms/android-[0-9][0-9] | sort -V | tail -1)"; PL="$PD/android.jar"
rm -rf out && mkdir -p out/cls out/dex
"$BT/aapt2" compile --dir res -o out/res.zip
"$BT/aapt2" link -o out/base.apk -I "$PL" --manifest AndroidManifest.xml --min-sdk-version 24 --target-sdk-version 29 --version-code 1 --version-name 1 out/res.zip
javac -encoding UTF-8 --release 8 -cp "$PL" -d out/cls src/com/lite/kb/*.java
"$BT/d8" --release --min-api 24 --lib "$PL" --output out/dex $(find out/cls -name '*.class')
cp out/base.apk out/app.apk
(cd out/dex && zip -q -j -9 ../app.apk classes.dex)
"$BT/zipalign" -f 4 out/app.apk out/aligned.apk
S="--ks ec.jks --ks-pass pass:litekb12 --key-pass pass:litekb12 --v3-signing-enabled false"
# lean: v1 (JAR) signature only, no 4 KB signing-block padding
"$BT/apksigner" sign $S --v1-signing-enabled true --v2-signing-enabled false --out LiteKB.apk out/aligned.apk
# safe: v1+v2 (page padded)
"$BT/apksigner" sign $S --v1-signing-enabled true --v2-signing-enabled true --out LiteKB-v2.apk out/aligned.apk
ls -l LiteKB.apk LiteKB-v2.apk
