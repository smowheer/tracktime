# tracktime
A Claude-developed Android home screen widget for simple time tracking.

The widget has two buttons, one per employer. Press a button to start its timer, and press the same
button again to stop it. Only one timer runs at a time: pressing the other button stops the first
timer and starts the second. A timer that is still running at midnight stops at 00:00:00.

The widget is 3 cells wide and 1 high. Each button shows that employer's total for today, and below it the
current timer or "Stopped". The pencil on the right shows the sum of both on the same line. It
opens the app, which lists the tracked times by day. Each day shows its total per employer, their sum, and the time
spent on breaks. Tap a day to show or hide its entries. Tap an entry to change its employer, start or
end, or to delete it, and hold one to select several and delete them together. Hold a day to
select all of its entries. In the app's settings you can name the buttons, pick their colors,
add the widget to the home screen, and delete all tracked times. The installed version is shown at the top of the settings.
The app has no internet access. If the phone's own backup is on, Android may include the tracked times
in it. Android 8.0 or later is required.

## Build

With the Android SDK installed:

    ./gradlew testDebugUnitTest assembleDebug

The APK is written to `app/build/outputs/apk/debug/`. It is signed with the debug key of the computer
that built it, and Android won't install an APK over one signed with another key. Uninstalling the
app deletes its tracked times. To sign with a key of your own, set `TRACKTIME_KEYSTORE` and
`TRACKTIME_KEYSTORE_PASSWORD` and run `./gradlew assembleRelease`.

## Goals and requirements

What the app should do, and why, is written down in [`.rdd/`](.rdd/README.md), using
[rdd-metamodel](https://github.com/smowheer/rdd-metamodel). Check it with `sh .rdd/check.sh`, which
needs Rust.
