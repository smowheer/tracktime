# REQ-0010: Stop a running timer at midnight

A timer that is still running at midnight shall be stopped. Nobody works at that time here, so it was
left running by accident.

## Status

Approved by Smowheer on 2026-12-31

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: A timer running at midnight is saved as an entry that ends at 00:00:00, and no timer runs after it.
- AC-2: The entry ends at 00:00:00 even if the phone was asleep or switched off at midnight.
- AC-3: A button press after midnight never lengthens the old entry.
- AC-4: If the widget still shows the old timer as running after midnight, pressing its button only stops it.
- AC-5: Any other button press after midnight starts a new timer.

## Verification

- AC-1: Test `timer left running stops at midnight when the widget refreshes` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-2: Test `timer left running for days still stops at its first midnight` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-3: Test `pressing the button of an overnight timer only stops it` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt) and Test `pressing the other button after midnight starts it` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-4: Test `pressing the button of an overnight timer only stops it` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-5: Test `pressing the other button after midnight starts it` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt) and Test `pressing the same button after a midnight stop starts a new timer` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
