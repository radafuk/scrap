#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
bt=${BT:-"$ANDROID_HOME/build-tools/35.0.0"}
api=${API:-"$ANDROID_HOME/platforms/android-35/android.jar"}
out=$(mktemp -d "$PWD/build.XXXXXXXX")
trap 'rm -rf "$out"' EXIT
java -m jdk.compiler/com.sun.tools.javac.Main -d "$out/tests" src/Casing.java tests/Test.java
java -cp "$out/tests" org.fellas.nafokeys.Test
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -classpath "$api" -d "$out/classes" src/*.java
"$bt/aapt2" compile --dir res -o "$out/res.zip"
"$bt/aapt2" link -I "$api" --manifest AndroidManifest.xml -o "$out/app.apk" "$out/res.zip"
"$bt/d8" --min-api 26 --lib "$api" --output "$out" "$out"/classes/org/fellas/nafokeys/*.class
zip -qj "$out/app.apk" "$out/classes.dex"
"$bt/zipalign" -f 4 "$out/app.apk" "$out/aligned.apk"
key=${KEYSTORE:-"$HOME/.nafo-test.p12"}
if [ ! -f "$key" ]; then
    (umask 077; keytool -genkeypair -keystore "$key" -alias nafo -keyalg RSA -keysize 3072 -validity 3650 -dname "CN=NAFO Keyboard Test" -storepass:env NAFO_PASS)
fi
"$bt/apksigner" sign --ks "$key" --ks-pass env:NAFO_PASS --out NAFO.apk "$out/aligned.apk"
"$bt/apksigner" verify --verbose NAFO.apk
"$bt/aapt2" dump permissions NAFO.apk
sha256sum NAFO.apk
