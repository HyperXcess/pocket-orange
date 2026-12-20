#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
sdk=${ANDROID_HOME:?Set ANDROID_HOME to your Android SDK directory}
export PATH="$sdk/build-tools/34.0.0:$PATH"
jar="$sdk/platforms/android-34/android.jar"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mkdir -p "$out/classes" build
source dependencies.sh
aapt2 compile --dir res -o "$out/res.zip"
aapt2 link --java "$out" -o "$out/base.apk" -I "$jar" --manifest AndroidManifest.xml "$out/res.zip"
javac --release 8 -cp "$jar:build/deps/*" -d "$out/classes" Keys.java Orange.java Status.java Dashboard.java EditorSession.java PairSetup.java PairPad.java PairReceiver.java "$out/local/pocket/orange/R.java"
java -cp build/deps/dex-tool.bin com.android.tools.r8.D8 --lib "$jar" --min-api 31 --output "$out" "$out"/classes/local/pocket/orange/*.class build/deps/*.jar
zip -qj "$out/base.apk" "$out"/classes*.dex
(cd "$out" && zip -qr base.apk lib)
zip -qr "$out/base.apk" third-party
zipalign -f 4 "$out/base.apk" "$out/aligned.apk"
key=${POCKET_KEYSTORE:-build/local.jks}
if [[ ! -f "$key" ]]; then
  keytool -genkeypair -keystore "$key" -alias orange -keyalg RSA -validity 10000 -dname CN=PocketOrange
fi
apksigner sign --ks "$key" --out build/Pocket-Orange.apk "$out/aligned.apk"
apksigner verify --print-certs build/Pocket-Orange.apk
