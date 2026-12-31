# REQ-0008: Never lose or corrupt tracked times

Tracked times shall survive everything that normally happens to an app on a phone.

## Status

Approved by Smowheer on 2026-12-31

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: Saved times still load after the app is closed and started again.
- AC-2: Installing a newer released version over an older one keeps all times and settings.
- AC-3: After the phone restarts on the same day, a running timer continues with the right elapsed time.
- AC-4: After a force stop, opening the app once makes the widget's buttons work again.
- AC-5: Setting the phone's clock back never produces an entry with a negative duration.

## Verification

- AC-1: Test `times saved by version 0_1 still load after the app restarts` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-1: Test `saved times never end with a line break` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-2: Unverified: tried on an emulator for version 0.3, but no written review exists.
- AC-3: Unverified: no test or written review exists.
- AC-4: Unverified: tried on an emulator for version 0.2, but no written review exists.
- AC-5: Test `clock set back never gives a negative session` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
