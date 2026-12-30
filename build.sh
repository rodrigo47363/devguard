#!/bin/bash
# Compila y firma DevGuard (toggle local sin dependencias externas).
set -euo pipefail

BASE="$HOME/Android/Sdk/build-tools/36.0.0"
PLATFORM="$HOME/Android/Sdk/platforms/android-36/android.jar"
SRC="$HOME/devguard"
OUT="$SRC/build"

rm -rf "$OUT"
mkdir -p "$OUT/res" "$OUT/gen" "$OUT/classes" "$OUT/dex"

echo "[1/6] Compilando recursos"
"$BASE/aapt2" compile --dir "$SRC/res" -o "$OUT/res/compiled.zip"

echo "[2/6] Generando R.java y enlazando"
"$BASE/aapt2" link \
  -o "$OUT/base.apk" \
  -I "$PLATFORM" \
  --manifest "$SRC/AndroidManifest.xml" \
  --java "$OUT/gen" \
  --min-sdk-version 24 \
  --target-sdk-version 34 \
  "$OUT/res/compiled.zip"

echo "[3/6] Compilando Java"
find "$SRC/src" "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -source 8 -target 8 -nowarn \
  -classpath "$PLATFORM" \
  -d "$OUT/classes" \
  @"$OUT/sources.txt" 2>&1 | grep -v 'bootstrap class path' || true

echo "[4/6] Generando DEX"
find "$OUT/classes" -name '*.class' > "$OUT/classes.txt"
"$BASE/d8" --release --min-api 24 --lib "$PLATFORM" \
  --output "$OUT/dex" @"$OUT/classes.txt"

echo "[5/6] Empaquetando + zipalign"
cp "$OUT/base.apk" "$OUT/app-unsigned.apk"
(cd "$OUT/dex" && zip -q -j "$OUT/app-unsigned.apk" classes.dex)
"$BASE/zipalign" -f -p 4 "$OUT/app-unsigned.apk" "$OUT/app-aligned.apk"

echo "[6/6] Firmando"
KS="$SRC/keystore.jks"
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias devguard -keyalg RSA \
    -keysize 2048 -validity 10000 \
    -storepass devguard -keypass devguard \
    -dname "CN=DevGuard, OU=Local, O=Local, L=Local, S=Local, C=MX" >/dev/null 2>&1
fi
"$BASE/apksigner" sign --ks "$KS" --ks-pass pass:devguard \
  --key-pass pass:devguard --out "$SRC/DevGuard.apk" "$OUT/app-aligned.apk"

"$BASE/apksigner" verify "$SRC/DevGuard.apk" && echo "OK -> $SRC/DevGuard.apk"
