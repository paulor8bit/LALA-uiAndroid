#!/usr/bin/env bash
# Builds the APK without Gradle using Ubuntu packages:
#   apt-get install android-sdk-platform-23 aapt apksigner zipalign dalvik-exchange
set -euo pipefail
cd "$(dirname "$0")"
SDK_JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
OUT=build
rm -rf "$OUT" && mkdir -p "$OUT/gen" "$OUT/classes"

aapt package -f -m -J "$OUT/gen" -M AndroidManifest.xml -S res -A assets -I "$SDK_JAR" \
     -F "$OUT/unsigned.apk"
javac -source 8 -target 8 -encoding UTF-8 -nowarn -Xlint:-options \
      -bootclasspath "$SDK_JAR" -d "$OUT/classes" \
      $(find src "$OUT/gen" -name '*.java')
dalvik-exchange --dex --min-sdk-version=23 --output="$OUT/classes.dex" "$OUT/classes"
(cd "$OUT" && zip -q unsigned.apk classes.dex)

KS=keystore/debug.jks
if [ ! -f "$KS" ]; then
  mkdir -p keystore
  keytool -genkeypair -keystore "$KS" -storepass android -keypass android -alias lala \
          -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=LALA Home" >/dev/null 2>&1
fi
zipalign -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
apksigner sign --ks "$KS" --ks-pass pass:android --key-pass pass:android \
          --out LALA-Home.apk "$OUT/aligned.apk"
apksigner verify LALA-Home.apk && echo "OK -> LALA-Home.apk"
