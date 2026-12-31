# REQ-0009: Keep the data on the phone

Tracked times shall stay on the phone. The README promises this already.

## Status

Proposed

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: The app cannot use the internet: it does not request that permission.
- AC-2: Android's backup does not copy tracked times off the phone.

## Open questions

- Should the phone's own backup be allowed to include the tracked times? Turning it off keeps the
  README's promise but loses the times when the phone is lost or replaced. Leaving it on means AC-2
  and the README have to change.

## Verification

- AC-1: Review in [RDD reviews](../../docs/rdd-reviews.md) on 2026-12-31 at `df9cee3`
- AC-2: Unverified: known failure. The manifest sets `android:allowBackup="true"`, so Android may
  copy the data to the user's Google account when phone backup is on.
