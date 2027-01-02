# quicktome
my approach for a "note-taking" app, but obviously it can do more...

quicktome is an Android app for capturing any thought quickly and sorting it
later. Its goals and requirements are in [.rdd/](.rdd/README.md).

## Build

Needs JDK 21 and the Android SDK (platform 36), with `ANDROID_HOME` set.

```sh
./gradlew testDebugUnitTest   # tests, no phone or emulator needed
./gradlew assembleRelease     # app/build/outputs/apk/release/
```

The release is signed only when `QUICKTOME_KEYSTORE` (path) and
`QUICKTOME_KEYSTORE_PASSWORD` are set. The key is not in this repository. Always
sign with the same key and raise `versionCode`: Android refuses an update that is
signed differently, and uninstalling the app deletes its notes.
