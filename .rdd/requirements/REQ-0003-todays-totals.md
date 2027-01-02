# REQ-0003: Show today's totals on the widget

The widget shall always show how much was worked today for each employer and for both together.

## Status

Approved by Smowheer on 2027-01-02

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: A stopped widget shows today's total per employer and their sum.
- AC-2: While a timer runs, its employer's total and the sum include the running time and count up.
- AC-3: Of an entry that crosses midnight, only the part since midnight counts as today.
- AC-4: The totals start again within 10 minutes after midnight, or when the phone next wakes up.

## Verification

- AC-1: Test `stopped widget shows a total per employer and the sum` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-2: Test `running widget counts the timer in the totals` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-2: Test `totals show even if an older version had hidden them` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-3: Test `today counts only time after midnight` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-4: Unverified: `widget refreshes at the next midnight` only shows that a refresh is scheduled.
