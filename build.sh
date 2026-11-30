#!/usr/bin/env bash
# Builds dist/pass-the-remote.html (offline, fonts embedded) and dist/pass-the-remote.apk.
# Needs: python3 (+ cryptography), JDK, aapt2 + android-framework.jar (from apktool-lib), dx (com.jakewharton.android.repackaged:dalvik-dx).
set -euo pipefail
cd "$(dirname "$0")"
: "${AAPT2:?set AAPT2 to the aapt2 binary}" "${FRAMEWORK:?set FRAMEWORK to android-framework.jar}" "${DX_JAR:?set DX_JAR to the dalvik-dx jar}"
VERSION_NAME="${VERSION_NAME:-$(tr -d '[:space:]' < VERSION)}"
# 1.2 -> 10200, 1.10.3 -> 11003: always grows with the version
VERSION_CODE="${VERSION_CODE:-$(echo "$VERSION_NAME" | awk -F. '{print $1*10000 + $2*100 + $3}')}"
export VERSION_NAME
mkdir -p dist build
python3 - <<'PY'
import re
import os
s=open('web/page.html').read().replace('__APP_VERSION__',os.environ['VERSION_NAME'])
s=re.sub(r'<link rel="preconnect"[^>]*>\n<link rel="stylesheet"[^>]*>','<style>'+open('web/fonts-inline.css').read()+'</style>',s)
head='<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">'
open('dist/pass-the-remote.html','w').write(head+s+'</html>')
PY
mkdir -p android/app/assets && cp dist/pass-the-remote.html android/app/assets/index.html
rm -rf build/stubs build/classes && mkdir -p build/stubs build/classes
javac -nowarn --release 8 -Xlint:-options -d build/stubs $(find android/stubs -name '*.java')
javac --release 8 -Xlint:-options -cp build/stubs -d build/classes android/java/com/passtheremote/tv/*.java
java -cp "$DX_JAR" com.android.dx.command.Main --dex --min-sdk-version=24 --output=build/classes.dex build/classes
"$AAPT2" compile --dir android/app/res -o build/res.zip
"$AAPT2" link -I "$FRAMEWORK" --manifest android/app/AndroidManifest.xml -A android/app/assets \
  --min-sdk-version 24 --target-sdk-version 34 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  -o build/base.apk build/res.zip
python3 android/sign_apk.py build/base.apk build/classes.dex "${KEY_DIR:-keys}" dist/pass-the-remote.apk
