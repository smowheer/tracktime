# REQ-0009: Keep the app offline

The app itself shall not send tracked times anywhere.

## Status

Approved by Smowheer on 2026-12-31

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: The app cannot use the internet: it does not request that permission.

## Out of scope

- Backups. The app offers none of its own and promises nothing about the phone's backup, which may
  include the tracked times.

## Verification

- AC-1: Review in [RDD reviews](../../docs/rdd-reviews.md) on 2026-12-31 at `fe366fb`
