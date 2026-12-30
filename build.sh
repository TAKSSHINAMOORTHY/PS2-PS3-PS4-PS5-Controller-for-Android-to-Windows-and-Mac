#!/bin/bash
set -eu
sdk=${ANDROID_HOME:-$HOME/Library/Android/sdk}
export PATH="$sdk/build-tools/35.0.0:$PATH"
jar="$sdk/platforms/android-35/android.jar"
mkdir -p build
classes=$(mktemp -d build/classes.XXXXXX)
mkdir -p build/render
javac --release 8 -d build/render Render.java Layout.java Report.java
java -Djava.awt.headless=true -cp build/render dev.tak.pulsepad.Render
javac --release 8 -cp "$jar" -d "$classes" Pad.java BluetoothLayout.java Bindings.java Skin.java LinkChoice.java Layout.java Report.java Dsu.java
d8 --min-api 28 --lib "$jar" --output build "$classes"/dev/tak/pulsepad/*.class
mkdir -p build/res/{drawable,mipmap-anydpi-v26,values}
cp omni_mark.xml build/res/drawable/
cp omni_icon.xml build/res/mipmap-anydpi-v26/
cp omni_colors.xml build/res/values/
aapt2 compile --dir build/res -o build/icons.zip
aapt2 link build/icons.zip -A build/art -I "$jar" --manifest AndroidManifest.xml -o build/app.apk
(cd build; zip -q app.apk classes.dex)
zipalign -f 4 build/app.apk build/aligned.apk
umask 077
if [ ! -e ../.pulse-sign ]; then
 openssl rand -hex 28 > ../.pulse-sign
fi
export PASS=$(cat ../.pulse-sign)
if [ ! -e ../pulse.p12 ]; then
 keytool -genkeypair -alias pulse -keystore ../pulse.p12 -storepass:env PASS -keyalg RSA -keysize 3072 -validity 10000 -dname CN=OmniPad
fi
apksigner sign --ks ../pulse.p12 --ks-pass env:PASS --out OmniPad.apk build/aligned.apk
apksigner verify --verbose OmniPad.apk
