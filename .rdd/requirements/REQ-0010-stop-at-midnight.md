# REQ-0010: Stop a running timer at midnight

A timer that is still running at midnight shall be stopped. Nobody works at that time here, so it was
left running by accident.

## Status

Proposed

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: A timer running at midnight is saved as an entry that ends at 00:00:00, and no timer runs after it.
- AC-2: The entry ends at 00:00:00 even if the phone was asleep or switched off at midnight.
- AC-3: The next button press after midnight starts a new timer and does not lengthen the old entry.

## Verification

- AC-1: Unverified: not built yet. Version 0.4 lets the timer run on.
- AC-2: Unverified: not built yet.
- AC-3: Unverified: not built yet.
