# REQ-0001: Start and stop with the same button

The home screen widget shall have one button per employer. The same button starts and stops that
employer's timer.

## Status

Approved by Smowheer on 2026-12-31

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: Pressing the button of a stopped employer starts its timer.
- AC-2: Pressing the button of the running employer stops its timer and saves an entry.
- AC-3: The button of the running employer shows the elapsed time, counting up.

## Verification

- AC-1: Test `same button starts and stops` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-2: Test `same button starts and stops` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-3: Test `running button shows the elapsed time and the other does not` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
