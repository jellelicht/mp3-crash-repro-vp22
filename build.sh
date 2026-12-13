#!/usr/bin/env bash
# Builds build/mp3-crash-demo.apk without the Android SDK or Gradle.
# Needs java/javac/keytool, plus these in $TOOLS (see README):
#   android.jar (platform-36), aapt2 (runnable), r8.jar, apksig-8.13.0.jar
set -euo pipefail
cd "$(dirname "$0")"
TOOLS=${TOOLS:-$HOME/.cache/mp3-demo-tools}
B=build

rm -rf $B && mkdir -p $B/classes $B/dex

"$TOOLS/aapt2" link -o $B/unaligned.apk -I "$TOOLS/android.jar" \
	--manifest AndroidManifest.xml -A assets -0 mp3 \
	--min-sdk-version 21 --target-sdk-version 36 \
	--version-code 1 --version-name 1.0

javac --release 11 -cp "$TOOLS/android.jar" -d $B/classes $(find src -name '*.java')
java -cp "$TOOLS/r8.jar" com.android.tools.r8.D8 --release --min-api 21 \
	--lib "$TOOLS/android.jar" --output $B/dex $(find $B/classes -name '*.class')
(cd $B/dex && zip -qj ../unaligned.apk classes.dex)

[ -f debug.p12 ] || keytool -genkeypair -storetype PKCS12 -keystore debug.p12 \
	-storepass android -keypass android -alias demo -keyalg RSA -keysize 2048 \
	-validity 10000 -dname "CN=mp3 crash demo"
java -cp "$TOOLS/apksig-8.13.0.jar" tools/Sign.java debug.p12 android demo \
	$B/unaligned.apk $B/mp3-crash-demo.apk
