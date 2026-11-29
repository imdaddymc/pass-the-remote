#!/usr/bin/env bash
# Builds dist/pass-the-remote.html (offline, fonts embedded) and dist/pass-the-remote.apk.
# Needs: python3 (+ cryptography), java, aapt2 + android-framework.jar (from apktool-lib), smali 2.5.2 jars.
set -euo pipefail
cd "$(dirname "$0")"
: "${AAPT2:?set AAPT2 to the aapt2 binary}" "${FRAMEWORK:?set FRAMEWORK to android-framework.jar}" "${SMALI_CP:?set SMALI_CP to the smali classpath}"
VERSION_CODE="${VERSION_CODE:-1}"; VERSION_NAME="${VERSION_NAME:-1.0}"
mkdir -p dist build
python3 - <<'PY'
import re
s=open('web/page.html').read()
s=re.sub(r'<link rel="preconnect"[^>]*>\n<link rel="stylesheet"[^>]*>','<style>'+open('web/fonts-inline.css').read()+'</style>',s)
head='<!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">'
open('dist/pass-the-remote.html','w').write(head+s+'</html>')
PY
mkdir -p android/app/assets && cp dist/pass-the-remote.html android/app/assets/index.html
java -cp "$SMALI_CP" org.jf.smali.Main assemble --api 24 -o build/classes.dex android/app/smali
"$AAPT2" compile --dir android/app/res -o build/res.zip
"$AAPT2" link -I "$FRAMEWORK" --manifest android/app/AndroidManifest.xml -A android/app/assets \
  --min-sdk-version 24 --target-sdk-version 34 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  -o build/base.apk build/res.zip
python3 android/sign_apk.py build/base.apk build/classes.dex "${KEY_DIR:-keys}" dist/pass-the-remote.apk
