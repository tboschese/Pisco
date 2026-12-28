#!/usr/bin/env bash
# Pacote AAB para a Google Play, com Android SDK e bundletool, sem Gradle.
set -eu
cd "$(dirname "$0")"
. scripts/env.sh
BT="$PISCO_BUILD_TOOLS"
JAR="$PISCO_ANDROID_JAR"
package=br.com.capi.tempo
[ -f "$JAR" ] && [ -x "$BT/aapt2" ] || { echo "Configure o SDK 36. Rode bash dev.sh check." >&2; exit 1; }

# O bundletool oficial fica fora do projeto. A versão e o resumo são fixos para o download ser conferido.
TOOL_VERSION=1.18.3
TOOL_SHA=a099cfa1543f55593bc2ed16a70a7c67fe54b1747bb7301f37fdfd6d91028e29
TOOL="${PISCO_BUNDLETOOL:-$HOME/.android/bundletool-all-$TOOL_VERSION.jar}"
if [ ! -e "$TOOL" ]; then
  mkdir -p "$(dirname "$TOOL")"
  echo "Baixando bundletool $TOOL_VERSION"
  curl -fsSL -o "$TOOL.part" "https://github.com/google/bundletool/releases/download/$TOOL_VERSION/bundletool-all-$TOOL_VERSION.jar"
  mv "$TOOL.part" "$TOOL"
fi
if [ -z "${PISCO_BUNDLETOOL:-}" ]; then
  echo "$TOOL_SHA  $TOOL" | shasum -a 256 -c - >/dev/null || { echo "O bundletool em $TOOL não confere com o resumo esperado. Apague o arquivo e rode de novo." >&2; exit 1; }
fi
bundletool() { java -jar "$TOOL" "$@"; }

# Chave de upload da Play. Fica fora do projeto, com a senha em um arquivo ao lado, legível só pelo dono.
KEY="${PISCO_UPLOAD_KEY:-$HOME/.android/pisco-upload.p12}"
PASS="${PISCO_UPLOAD_PASS_FILE:-${KEY%.p12}.pass}"
if [ ! -e "$KEY" ]; then
  [ ! -e "$PASS" ] || { echo "Existe a senha em $PASS sem a chave $KEY. Confira antes de gerar outra." >&2; exit 1; }
  mkdir -p "$(dirname "$KEY")"
  (umask 077
   openssl rand -base64 24 > "$PASS"
   keytool -genkeypair -keystore "$KEY" -storetype PKCS12 -alias upload -keyalg RSA -keysize 4096 -dname "CN=Pisco Upload" -validity 10950 -storepass:file "$PASS")
  echo "Chave de upload criada em $KEY. Guarde uma cópia dela e de $PASS fora deste computador."
fi
[ -r "$PASS" ] || { echo "Falta o arquivo de senha $PASS." >&2; exit 1; }

mkdir -p build
OUT="$(mktemp -d build/pisco.XXXXXXXX)"
trap 'rm -rf -- "$OUT"' EXIT
mkdir -p "$OUT/classes" "$OUT/base/manifest" "$OUT/base/dex"
grep -Fq "package=\"$package\"" AndroidManifest.xml || { echo "Identificador de pacote inesperado." >&2; exit 1; }

# A Play exige um código de versão novo a cada envio. Sem as variáveis vale o que está no manifesto.
version=()
[ -z "${PISCO_VERSION_CODE:-}" ] || version+=(--version-code "$PISCO_VERSION_CODE")
[ -z "${PISCO_VERSION_NAME:-}" ] || version+=(--version-name "$PISCO_VERSION_NAME")
# Sem --replace-version o aapt2 mantém a versão que já está no manifesto.
[ ${#version[@]} -eq 0 ] || version+=(--replace-version)
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link --proto-format -I "$JAR" -o "$OUT/proto.apk" --manifest AndroidManifest.xml -A assets "$OUT/res.zip" --min-sdk-version 28 --target-sdk-version 36 ${version[@]+"${version[@]}"}
unzip -q "$OUT/proto.apk" -d "$OUT/base"
mv "$OUT/base/AndroidManifest.xml" "$OUT/base/manifest/AndroidManifest.xml"

sources=()
while IFS= read -r -d '' file; do sources+=("$file"); done < <(find src -type f -name '*.java' -print0)
java --module jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -bootclasspath "$JAR:$BT/core-lambda-stubs.jar" -d "$OUT/classes" "${sources[@]}"
classes=()
while IFS= read -r -d '' file; do classes+=("$file"); done < <(find "$OUT/classes" -type f -name '*.class' -print0)
"$BT/d8" --release --min-api 28 --lib "$JAR" --output "$OUT/base/dex" "${classes[@]}"

(cd "$OUT/base" && zip -q -r ../base.zip .)
bundletool build-bundle --modules="$OUT/base.zip" --output="$OUT/Pisco.aab"
jarsigner -keystore "$KEY" -storetype PKCS12 -storepass:file "$PASS" -sigalg SHA256withRSA -digestalg SHA-256 "$OUT/Pisco.aab" upload >/dev/null
jarsigner -verify "$OUT/Pisco.aab" >/dev/null || { echo "Assinatura do pacote inválida." >&2; exit 1; }
bundletool validate --bundle="$OUT/Pisco.aab" >/dev/null

found="$(bundletool dump manifest --bundle="$OUT/Pisco.aab" --xpath /manifest/@package)"
[ "$found" = "$package" ] || { echo "Pacote incorreto: $found" >&2; exit 1; }
code="$(bundletool dump manifest --bundle="$OUT/Pisco.aab" --xpath /manifest/@android:versionCode)"
vname="$(bundletool dump manifest --bundle="$OUT/Pisco.aab" --xpath /manifest/@android:versionName)"
debug="$(bundletool dump manifest --bundle="$OUT/Pisco.aab" --xpath /manifest/application/@android:debuggable)"
[ "$debug" != true ] || { echo "O pacote está marcado como depurável." >&2; exit 1; }

mv "$OUT/Pisco.aab" build/Pisco.aab
echo "$package versão $vname código $code"
echo "AAB verificado em build/Pisco.aab"
