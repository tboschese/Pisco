# Carregado pelos comandos do projeto, sem modificar o perfil do shell.
if [ "$(uname -s)" = Darwin ]; then
  default_sdk="$HOME/Library/Android/sdk"
  if [ -z "${JAVA_HOME:-}" ]; then
    JAVA_HOME="$(/usr/libexec/java_home -v 21 2>/dev/null || true)"
    if [ -z "$JAVA_HOME" ] && [ -x "/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin/java" ]; then
      JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
    fi
  fi
else
  default_sdk="$HOME/Android/Sdk"
fi
if [ -n "${JAVA_HOME:-}" ]; then
  export JAVA_HOME
  export PATH="$JAVA_HOME/bin:$PATH"
fi
export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$default_sdk}}"
export PISCO_BUILD_TOOLS="${PISCO_BUILD_TOOLS:-$ANDROID_HOME/build-tools/36.0.0}"
export PISCO_ANDROID_JAR="${PISCO_ANDROID_JAR:-$ANDROID_HOME/platforms/android-36/android.jar}"
export PATH="$ANDROID_HOME/platform-tools:$PATH"

prepare_ide() {
  [ -f "$PISCO_ANDROID_JAR" ] || return 0
  mkdir -p build/ide
  local platform_dir
  platform_dir="$(cd "$(dirname "$PISCO_ANDROID_JAR")" && pwd -P)"
  ln -sfn "$platform_dir/$(basename "$PISCO_ANDROID_JAR")" build/ide/android.jar
}
