#!/bin/bash
set -eu
cd "$(dirname "$0")"
: "${TOOLS:?Set TOOLS to Android build tools}" "${ANDROID_JAR:?Use Android 36 android.jar}" "${ECJ:?Set ECJ to Eclipse compiler jar}"
mkdir -p out/classes
"$TOOLS/aapt2" compile --dir res -o out/resources.zip
"$TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml -A assets --java out -o out/base.apk out/resources.zip
java -jar "$ECJ" -nowarn -proc:none -source 1.8 -target 1.8 -bootclasspath "$ANDROID_JAR:$TOOLS/core-lambda-stubs.jar" -d out/classes src/store/hb/apk/*.java out/store/hb/apk/R.java
"$TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output out out/classes/store/hb/apk/*.class
(cd out && zip -q base.apk classes.dex)
if [ -z "${KEYSTORE:-}" ]; then cp out/base.apk out/HB-unsigned.apk; exit 0; fi
: "${STORE_PASS:?Set STORE_PASS}"
"$TOOLS/apksigner" sign --ks "$KEYSTORE" --ks-pass env:STORE_PASS --out out/HB-APK-Store.apk out/base.apk
"$TOOLS/apksigner" verify --verbose --print-certs out/HB-APK-Store.apk
