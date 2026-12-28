#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
. scripts/env.sh
fail() { echo "$*" >&2; exit 1; }
check_tests() {
  local version
  version="$(java --module jdk.compiler/com.sun.tools.javac.Main -version 2>/dev/null)" || fail "Instale um JDK completo. A versão usada é a 21."
  echo "$version"
  node -e 'if (+process.versions.node.split(".")[0]<22) process.exit(1)' 2>/dev/null || fail "Instale o Node.js 22 ou posterior."
  echo "Node $(node -v)"
}
check_sdk() {
  local tool
  echo "SDK $ANDROID_HOME"
  [ -f "$PISCO_ANDROID_JAR" ] || fail "Falta a plataforma Android 36 em $PISCO_ANDROID_JAR. Consulte README.md. Os testes de lógica funcionam sem o SDK."
  for tool in aapt aapt2 d8 zipalign apksigner; do
    [ -x "$PISCO_BUILD_TOOLS/$tool" ] || fail "Falta $tool em $PISCO_BUILD_TOOLS. Verifique o Build Tools 36.0.0."
  done
  [ -f "$PISCO_BUILD_TOOLS/core-lambda-stubs.jar" ] || fail "Pacote Build Tools incompleto."
  command -v zip >/dev/null || fail "Instale o utilitário zip."
  command -v keytool >/dev/null || fail "Falta keytool no JDK."
  prepare_ide
  echo "Ferramentas de compilação encontradas."
}
check_adb() {
  command -v adb >/dev/null || fail "Falta adb. Instale Android SDK Platform-Tools para usar um aparelho."
}
choose_device() {
  local available count
  available="$(adb devices | awk '$2=="device" {print $1}')"
  if [ -n "${ANDROID_SERIAL:-}" ]; then
    printf '%s\n' "$available" | grep -Fxq -- "$ANDROID_SERIAL" || fail "ANDROID_SERIAL não corresponde a um aparelho autorizado. Rode bash dev.sh devices."
    serial="$ANDROID_SERIAL"
  else
    count="$(printf '%s\n' "$available" | awk 'NF {n++} END {print n+0}')"
    [ "$count" = 1 ] || fail "Encontrei $count aparelhos autorizados. Rode bash dev.sh devices e selecione um com ANDROID_SERIAL."
    serial="$available"
  fi
}
case "${1:-help}" in
  check)
    check_tests
    check_sdk
    if command -v adb >/dev/null; then adb version; else echo "Sem adb. A compilação local continua disponível."; fi ;;
  test)
    check_tests
    bash test.sh ;;
  build|install)
    check_tests
    check_sdk
    if [ "$1" = install ]; then check_adb; choose_device; fi
    bash test.sh
    bash build.sh --dev
    if [ "$1" = install ]; then
      echo "Instalando Pisco Dev em $serial"
      adb -s "$serial" install -r build/Pisco-Dev.apk
    fi ;;
  bundle)
    check_tests
    check_sdk
    command -v jarsigner >/dev/null || fail "Falta jarsigner no JDK."
    bash test.sh
    bash bundle.sh ;;
  devices) check_adb; adb devices -l ;;
  help|-h|--help) echo 'bash dev.sh {check|test|build|bundle|devices|install}' ;;
  *) fail "Opção inválida. Use bash dev.sh help." ;;
esac
