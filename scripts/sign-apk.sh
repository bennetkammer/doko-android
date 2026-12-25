#!/bin/sh
# Sign a local sideload build. Keep .signing/ private and back it up for updates.
set -eu
cd "$(dirname "$0")/.."
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}}"
tools="$sdk/build-tools/34.0.0"
apk=app/build/outputs/apk/release/app-release-unsigned.apk
if [ ! -f "$apk" ] || [ ! -x "$tools/apksigner" ]; then
    echo "Build :app:assembleRelease and set ANDROID_HOME to an SDK with build-tools 34.0.0." >&2
    exit 1
fi
mkdir -p dist
(
    umask 077
    mkdir -p .signing
    if [ ! -e .signing/doko.p12 ]; then
        if [ -e .signing/password ]; then
            echo "Missing keystore. Restore your original .signing directory before updating." >&2
            exit 1
        fi
        openssl rand -hex 32 > .signing/password
        keytool -genkeypair -storetype PKCS12 -keystore .signing/doko.p12 \
            -storepass:file .signing/password -alias doko -keyalg RSA -keysize 3072 \
            -validity 12000 -dname "CN=Doko Android"
    fi
)
"$tools/apksigner" sign --ks .signing/doko.p12 --ks-pass file:.signing/password \
    --ks-key-alias doko --v4-signing-enabled false --out dist/Doko.apk "$apk"
"$tools/apksigner" verify --verbose dist/Doko.apk
"$tools/zipalign" -c 4 dist/Doko.apk
