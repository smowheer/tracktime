# tracktime
A Claude-developed Android home screen widget for simple time tracking.

The widget has two buttons, one per employer. Press a button to start its timer, and press the same
button again to stop it. Only one timer runs at a time: pressing the other button stops the first
timer and starts the second. When stopped, a button shows the time tracked today.

The widget is 3 cells wide and 2 high, with the buttons above each other. The pencil on its right side
opens the app, which lists the tracked times. Tap an entry there to change its employer, start or end,
or to delete it. In the app's settings you can name the buttons, pick their colors, hide today's time,
add the widget to the home screen, and delete all tracked times.
All data stays on the phone. Android 8.0 or later is required.

## Build

With the Android SDK installed:

    ./gradlew testDebugUnitTest assembleDebug

The APK is written to `app/build/outputs/apk/debug/`. It is signed with the debug key of the computer
that built it, and Android won't install an APK over one signed with another key. Uninstalling the
app deletes its tracked times. To sign with a key of your own, set `TRACKTIME_KEYSTORE` and
`TRACKTIME_KEYSTORE_PASSWORD` and run `./gradlew assembleRelease`.
