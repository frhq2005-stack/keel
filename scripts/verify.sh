#!/usr/bin/env bash
# Short output on purpose. Full log: build/verify.log
source "$(dirname "$0")/lib.sh"
mkdir -p build dist
[ -x ./gradlew ] || { echo "FAIL: no Gradle wrapper yet"; exit 1; }
# Robolectric + native-graphics screenshots are memory-hungry on this phone;
# one worker at a time prevents Compose idling timeouts under CPU starvation.
if ! ./gradlew test :app:assembleDebug :app:lintDebug --max-workers=1 --console=plain >build/verify.log 2>&1; then
  echo "FAIL. First errors:"
  grep -E '^e:|FAILED|What went wrong|error:|Lint found' -A2 build/verify.log | head -n 30
  exit 1
fi
apk=$(find app/build/outputs/apk/debug -name '*.apk' | head -n1)
[ -n "$apk" ] || { echo "FAIL: build passed but no APK"; exit 1; }
out="dist/keel-$(git rev-parse --short HEAD).apk"; cp "$apk" "$out"
echo "OK  APK: $out"
