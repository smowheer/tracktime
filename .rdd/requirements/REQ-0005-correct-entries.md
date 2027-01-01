# REQ-0005: Correct tracked times

Entries made by accident or at the wrong moment shall be correctable in the app, and the app shall be
reachable from the widget.

## Status

Approved by Smowheer on 2027-01-01

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: Pressing the pencil on the widget opens the app with the list of entries.
- AC-2: The list shows the newest entry first.
- AC-3: The employer and the end time of an entry can be changed.
- AC-4: The start time and the dates of an entry can be changed.
- AC-5: An end before the start is refused, and the saved entry stays as it was.
- AC-6: A single entry can be deleted, after a confirmation, without changing the others.
- AC-7: A running timer can be discarded from the list, without saving an entry.
- AC-8: The employer and start of a running timer can be corrected.
- AC-9: A change that makes an entry cross midnight is refused, and the saved entry stays as it was. An
  entry may end exactly at midnight.

## Verification

- AC-1: Test `edit button on the widget opens the app` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-2: Test `entries show seconds, newest first` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-3: Test `editing changes employer and times` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-4: Unverified: no test changes these fields in the dialog.
- AC-5: Test `end before start is refused` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-6: Test `deleting asks first and removes only that entry` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-7: Test `running timer can be discarded from the list` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-8: Test `running timer can be corrected or discarded` in [widget tests](../../app/src/test/java/io/github/smowheer/tracktime/TrackWidgetTest.kt)
- AC-9: Test `entry across midnight is refused` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
