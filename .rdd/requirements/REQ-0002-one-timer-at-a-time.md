# REQ-0002: Run only one timer at a time

At most one employer's timer shall run at any moment, so that no time is counted for both.

## Status

Proposed

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: Pressing the other employer's button stops the running timer, saves its entry, and starts the other.
- AC-2: Switching leaves no gap and no overlap between the two entries.

## Open questions

- Is this what the owner wants? Claude chose it while building version 0.1, and it was never
  confirmed. The alternative is that both timers can run at once.

## Verification

- AC-1: Test `second button works on its own and switches from the first` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-2: Test `switching leaves no gap between sessions` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
