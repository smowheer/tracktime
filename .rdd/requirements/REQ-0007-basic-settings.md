# REQ-0007: Offer basic settings

The app shall let the user adapt the two buttons and clear the tracked times. Settings stay few,
because simplicity matters more than flexibility.

## Status

Approved by Smowheer on 2026-12-31

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: Each employer can be given a name, which appears on its button.
- AC-2: A color can be chosen for each button and is kept.
- AC-3: The running button appears in its chosen color.
- AC-4: Deleting all tracked times also stops the timer, and keeps the names.
- AC-5: Deleting all tracked times asks for confirmation first.

## Verification

- AC-1: Test `names appear on the buttons and blank falls back to the default` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-2: Test `buttons start with different colors and keep a chosen one` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-3: Unverified: no test looks at the drawn color.
- AC-4: Test `deleting times stops the timer and keeps the names` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-5: Unverified: no test covers this dialog.
