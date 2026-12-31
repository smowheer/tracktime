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

- AC-1: Unverified: the app change and its tests are in pull request 5, which is not merged yet.
- AC-2: Unverified: the app change and its tests are in pull request 5, which is not merged yet.
- AC-3: Unverified: the app change and its tests are in pull request 5, which is not merged yet.
- AC-4: Unverified: the app change and its tests are in pull request 5, which is not merged yet.
- AC-5: Unverified: the app change and its tests are in pull request 5, which is not merged yet.
