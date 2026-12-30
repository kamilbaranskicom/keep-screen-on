#!/bin/sh
# Builds KeepScreenOn.apk without Gradle. Usage: ./build.sh
set -e
cd "$(dirname "$0")"
export JAVA_HOME="${JAVA_HOME:-/opt/homebrew/opt/openjdk@21}"
SDK="${ANDROID_HOME:-/opt/homebrew/share/android-commandlinetools}"
BT=$SDK/build-tools/36.0.0
JAR=$SDK/platforms/android-36/android.jar
rm -rf build/classes build/dex build/gen
mkdir -p build/classes build/dex
rm -f build/classes.jar
"$BT/aapt2" compile --dir res -o build/res.zip
mkdir -p build/gen
"$BT/aapt2" link --java build/gen -o build/nocode.apk -I "$JAR" --manifest AndroidManifest.xml build/res.zip
LIBS=$(ls libs/*.jar 2>/dev/null | tr '\n' ':')
"$JAVA_HOME/bin/javac" -nowarn --release 11 -cp "$JAR:$LIBS" -d build/classes $(find src build/gen -name '*.java')
"$JAVA_HOME/bin/jar" cf build/classes.jar -C build/classes .
"$BT/d8" --min-api 30 --lib "$JAR" --output build/dex build/classes.jar $(ls libs/*.jar 2>/dev/null)
cp build/nocode.apk build/packed.apk
(cd build/dex && zip -q -j ../packed.apk classes*.dex)
"$BT/zipalign" -f 4 build/packed.apk build/aligned.apk
[ -f key.jks ] || "$JAVA_HOME/bin/keytool" -genkeypair -keystore key.jks -storepass keepscreenon -keypass keepscreenon -alias klucz -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Keep screen on" 2>/dev/null
"$BT/apksigner" sign --ks key.jks --ks-pass pass:keepscreenon --out KeepScreenOn.apk build/aligned.apk
"$BT/apksigner" verify KeepScreenOn.apk && ls -la KeepScreenOn.apk | awk '{print "done:",$5,"bytes"}'
