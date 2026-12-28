#!/usr/bin/env bash
# Compilação direta com Android SDK, sem dependências de Gradle.
set -eu
cd "$(dirname "$0")"
. scripts/env.sh
BT="$PISCO_BUILD_TOOLS"
JAR="$PISCO_ANDROID_JAR"
case "${1:-}" in
  "") name=Pisco; package=br.com.capi.tempo ;;
  --dev) name=Pisco-Dev; package=br.com.capi.tempo.dev ;;
  *) echo "Use bash build.sh [--dev]" >&2; exit 2 ;;
esac
[ -f "$JAR" ] && [ -x "$BT/aapt2" ] || { echo "Configure o SDK 36. Rode bash dev.sh check." >&2; exit 1; }
prepare_ide
mkdir -p build
OUT="$(mktemp -d build/pisco.XXXXXXXX)"
trap 'rm -rf -- "$OUT"' EXIT
mkdir -p "$OUT/classes" "$OUT/dex"
if [ "$name" = Pisco-Dev ]; then
  bash scripts/manifest-dev.sh > "$OUT/AndroidManifest.xml"
else
  cp AndroidManifest.xml "$OUT/AndroidManifest.xml"
fi
grep -Fq "package=\"$package\"" "$OUT/AndroidManifest.xml" || { echo "Identificador de pacote inesperado." >&2; exit 1; }
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link -I "$JAR" -o "$OUT/unsigned.apk" --manifest "$OUT/AndroidManifest.xml" -A assets "$OUT/res.zip" --min-sdk-version 28 --target-sdk-version 36
sources=()
while IFS= read -r -d '' file; do sources+=("$file"); done < <(find src -type f -name '*.java' -print0)
java --module jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -bootclasspath "$JAR:$BT/core-lambda-stubs.jar" -d "$OUT/classes" "${sources[@]}"
classes=()
while IFS= read -r -d '' file; do classes+=("$file"); done < <(find "$OUT/classes" -type f -name '*.class' -print0)
"$BT/d8" --min-api 28 --lib "$JAR" --output "$OUT/dex" "${classes[@]}"
zip -q -j "$OUT/unsigned.apk" "$OUT/dex/"*.dex
"$BT/zipalign" -p -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
# Somente testes locais. A chave fica fora do projeto.
KEY="${PISCO_DEBUG_KEY:-$HOME/.android/capi-debug.p12}"
if [ ! -e "$KEY" ]; then
  mkdir -p "$(dirname "$KEY")"
  (umask 077; keytool -genkeypair -keystore "$KEY" -storetype PKCS12 -alias capi -keyalg RSA -keysize 2048 -dname "CN=Pisco Android Test" -validity 10950 -storepass android -keypass android)
fi
"$BT/apksigner" sign --ks "$KEY" --ks-key-alias capi --ks-pass pass:android --out "$OUT/$name.apk" "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose "$OUT/$name.apk"
"$BT/zipalign" -c 4 "$OUT/$name.apk"
"$BT/aapt" dump badging "$OUT/$name.apk" > "$OUT/info"
grep -Fq "package: name='$package'" "$OUT/info" || { echo "Pacote incorreto." >&2; exit 1; }
grep -Fq "launchable-activity: name='br.com.capi.tempo.MainActivity'" "$OUT/info" || { echo "Activity de abertura incorreta." >&2; exit 1; }
mv "$OUT/$name.apk" "build/$name.apk"
head -n 1 "$OUT/info"
echo "APK verificado em build/$name.apk"
