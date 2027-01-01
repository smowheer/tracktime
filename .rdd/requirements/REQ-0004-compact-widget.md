# REQ-0004: Fit the widget in 3x1 cells

The widget shall take little space on the home screen and still be easy to read and press. Its text shall
stay in place, so that the eye finds the same thing in the same spot.

## Status

Approved by Smowheer on 2027-01-01

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: A newly added widget is 3 cells wide and 1 cell high.
- AC-2: The two buttons are side by side, with the pencil and the sum to their right.
- AC-3: Names, times, and totals are readable without being cut off, with the owner's own employer names.
- AC-4: Today's totals of both employers and their sum are on one line, whether or not a timer runs.
- AC-5: Starting or stopping a timer does not move any name, total, or sum.
- AC-6: Names, times, totals, and the sum are always centered, also when a time reaches one hour.
- AC-7: The two buttons and the Today part look like one connected widget.
- AC-8: The widget follows the phone's light or dark theme.

## Verification

- AC-1: Unverified: needs a look at the owner's phone.
- AC-2: Unverified: needs a look at the owner's phone.
- AC-3: Unverified: needs a look at the owner's phone.
- AC-4: Test `totals and sum are on one line, running or not` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-5: Test `starting or stopping a timer moves no name, total or sum` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-6: Test `names, times, totals and the sum are always centered` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-7: Unverified: needs a look at the owner's phone.
- AC-8: Test `widget follows the light and the dark theme` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
