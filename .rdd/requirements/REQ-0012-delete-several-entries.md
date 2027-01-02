# REQ-0012: Delete several entries at once

Several incorrect entries shall be deletable in one go.

## Status

Approved by Smowheer on 2027-01-02

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: Holding an entry selects it, and tapping other entries then adds or removes them.
- AC-2: The number of selected entries is shown while selecting.
- AC-3: Deleting the selected entries asks for one confirmation that states their number.
- AC-4: Only the selected entries are deleted.
- AC-5: Selecting can be cancelled without changing anything.
- AC-6: Hiding a day's entries also unselects them, so nothing out of sight is deleted.
- AC-7: Holding a day opens it and selects all of its entries. A running timer is not selected.

## Verification

- AC-1: Test `selected entries are deleted together after one confirmation` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-2: Test `selected entries are deleted together after one confirmation` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-3: Test `selected entries are deleted together after one confirmation` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-4: Test `selected entries are deleted together after one confirmation` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-5: Test `selecting can be cancelled` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-6: Test `closing a day unselects its entries` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
- AC-7: Test `holding a day selects all its entries but not the running timer` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
