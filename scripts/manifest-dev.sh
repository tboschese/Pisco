#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
# O nome Java das classes continua igual nos dois pacotes.
sed -e 's/package="br\.com\.capi\.tempo"/package="br.com.capi.tempo.dev"/' \
    -e 's/android:label="Pisco"/android:label="Pisco Dev"/' \
    -e 's/android:name="\./android:name="br.com.capi.tempo./g' AndroidManifest.xml
