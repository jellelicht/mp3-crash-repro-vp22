# c2.mtk.mp3.decoder crash repro

Loads a 1 s MP3 (`assets/clip.mp3`, public domain) into a `SoundPool` every 1.5 s.
On MTK devices that pick `c2.mtk.mp3.decoder`  the codec service crashes when the
decoder is released (second `C2SoftMtkMp3Dec: onRelease()`):

    scudo: Scudo ERROR: misaligned pointer when deallocating address 0x...c

Seen on Volla Phone 22 (Android 16).

## Build

Prebuilt APK: see Releases (tags `v*`), or the artifact of any CI run.

    ./build.sh   # needs java, javac, keytool, zip; tools in $TOOLS

`$TOOLS` (default `~/.cache/mp3-demo-tools`): `android.jar` (platform-36), `aapt2`,
`r8.jar`, `apksig-8.13.0.jar`.

## Run

    adb install -r build/mp3-crash-demo.apk
    adb logcat -c
    adb shell am start -n demo.mp3crash/.MainActivity [--ei pools N] [--ei repeat N]
    adb logcat | grep -E 'Scudo ERROR|C2SoftMtkMp3Dec|died'
