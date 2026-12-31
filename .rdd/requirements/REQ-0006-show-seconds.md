# REQ-0006: Show seconds everywhere

Times are recorded with seconds, so every time and duration shall be shown with seconds. Leaving them
out was confusing.

## Status

Proposed

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: Each entry shows its start, end, and duration with seconds.
- AC-2: The totals on the widget show seconds.
- AC-3: The duration shown is exactly the difference between the start and end shown.
- AC-4: Every duration, on the widget and in the app, is shown as hh:mm:ss with two digits each, such as 00:45:10.

## Verification

- AC-1: Test `entries show seconds, newest first` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-2: Test `stopped widget shows a total per employer and the sum` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-3: Test `duration matches the seconds shown for start and end` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-4: Test `times read hh mm ss, stopped and running` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt) and Test `widget is redrawn when a running time reaches 1 or 10 hours` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
