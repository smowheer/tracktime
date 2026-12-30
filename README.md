# tracktime
A Claude-developed Android home screen widget for simple time tracking.

The widget has two buttons, one per employer. Press a button to start its timer, and press the same
button again to stop it. Only one timer runs at a time: pressing the other button stops the first
timer and starts the second. When stopped, a button shows the time tracked today.

The widget is 3 cells wide and 2 high, with the buttons above each other. Open the app to name the
buttons, pick their colors, hide today's time, add the widget to the home screen, and see or delete
the tracked times.
All data stays on the phone. Android 8.0 or later is required.

## Build

With the Android SDK installed:

    ./gradlew testDebugUnitTest assembleDebug

The APK is written to `app/build/outputs/apk/debug/`. The GitHub "Build" workflow also attaches an
APK to each run. Those builds are signed with a throwaway key, so Android won't install one over
another, and uninstalling the app deletes its tracked times. Set `TRACKTIME_KEYSTORE` and
`TRACKTIME_KEYSTORE_PASSWORD` and run `./gradlew assembleRelease` to sign with a key of your own.
