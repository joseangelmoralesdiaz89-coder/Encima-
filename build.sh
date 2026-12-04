#!/data/data/com.termux/files/usr/bin/bash
set -e
cd "$(dirname "$0")"
rm -rf build/gen build/obj build/apk && mkdir -p build/gen build/obj build/apk
rm -f ~/storage/downloads/encima.apk ~/storage/downloads/encima.apk.idsig
aapt2 compile --dir res -o build/obj/res.zip
aapt2 link -o build/apk/unsigned.apk \
  -I android.jar \
  --min-sdk-version 26 \
  --target-sdk-version 34 \
  --manifest AndroidManifest.xml \
  --java build/gen \
  build/obj/res.zip
javac -source 1.8 -target 1.8 -Xlint:-options -cp android.jar -d build/obj $(find src build/gen -name "*.java")
dx --dex --min-sdk-version=26 --output=build/apk/classes.dex build/obj
cd build/apk && zip -q -u unsigned.apk classes.dex && cd ../..
PKG_TO_SIGN="build/apk/unsigned.apk"
if command -v zipalign >/dev/null 2>&1; then
  zipalign -f -p 4 build/apk/unsigned.apk build/apk/aligned.apk
  PKG_TO_SIGN="build/apk/aligned.apk"
fi
apksigner sign --ks encima.keystore --ks-pass pass:encima123 --key-pass pass:encima123 \
  --out ~/storage/downloads/encima.apk "$PKG_TO_SIGN"
ls -lh ~/storage/downloads/encima.apk
echo "✔ APK listo en Descargas: ~/storage/downloads/encima.apk"
