# Quest Utility

Read-only info app for Quest 3 / 3S. It does not root or modify the headset.

## Build
1. Open this folder in Android Studio and let it sync (needs internet).
2. Build > Build APK(s). Output: app/build/outputs/apk/debug/app-debug.apk

## Install
1. Turn on Developer Mode for the headset in the Meta Horizon phone app.
2. Connect USB and accept the debugging prompt in the headset.
3. adb install -r app-debug.apk
4. Open it from the app library under Unknown Sources.
