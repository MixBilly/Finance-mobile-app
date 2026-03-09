#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

JAVA_17="/root/.local/share/mise/installs/java/17.0.2"
if [[ -d "$JAVA_17" ]]; then
  export JAVA_HOME="$JAVA_17"
  export PATH="$JAVA_HOME/bin:$PATH"
fi

if [[ -z "${ANDROID_SDK_ROOT:-}" && -f "$ROOT_DIR/local.properties" ]]; then
  sdk_from_props=$(sed -n 's/^sdk.dir=//p' "$ROOT_DIR/local.properties" | tail -n1 | sed 's#\\:#:#g' | sed 's#\\\\#/#g')
  if [[ -n "$sdk_from_props" ]]; then
    export ANDROID_SDK_ROOT="$sdk_from_props"
  fi
fi

if [[ -z "${ANDROID_SDK_ROOT:-}" ]]; then
  echo "ANDROID_SDK_ROOT non impostata."
  echo "Imposta ANDROID_SDK_ROOT oppure crea local.properties con sdk.dir=/percorso/android-sdk"
  exit 2
fi

cd "$ROOT_DIR"
gradle assembleDebug --stacktrace

APK_PATH="$ROOT_DIR/app/build/outputs/apk/debug/app-debug.apk"
if [[ -f "$APK_PATH" ]]; then
  echo "APK generato: $APK_PATH"
else
  echo "Build completata ma APK non trovato in $APK_PATH"
  exit 3
fi
