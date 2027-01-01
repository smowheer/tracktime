# REQ-0011: Summarize each day in the history

The list of tracked times shall be grouped by day, with a summary for each day, so that the time
worked and the time spent on breaks can be read at a glance, also the day after.

## Status

Approved by Smowheer on 2027-01-01

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: Each day with entries has a summary with the total per employer and their sum.
- AC-2: When the app opens, today's entries are shown and past days show only their summary.
- AC-3: Tapping a day's summary shows or hides its entries.
- AC-4: While a timer runs, today's summary includes the running time and counts up.
- AC-5: Each day's summary shows the break time: the time between the day's first start and last stop in
  which no timer ran.
- AC-6: While no timer runs, the time since the last stop does not count as a break yet.

## Verification

- AC-1: Test `each day shows its totals and breaks` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-2: Test `only today is open at first and tapping a day opens or closes it` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-3: Test `only today is open at first and tapping a day opens or closes it` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-4: Test `today's summary counts the running timer up` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-5: Test `each day shows its totals and breaks` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-5: Test `overlapping entries add no break and hide none` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-6: Test `break ends when a timer starts and not before` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
