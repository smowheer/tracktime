# ADR-0004: Hand out APK files signed with one fixed key

## Status

Accepted by Smowheer on 2026-12-31

## Context

The app is installed directly from a file, not from a store. Android installs an update over an
existing app only if both have the same signature. Uninstalling deletes the tracked times.

This record was written on 2026-12-31, after the fact, from the code and its history.

## Decision

Sign every APK that is handed out with the same key and raise its version code each time. Keep the key
and its password outside this public repository.

## Consequences

- Updates keep the tracked times.
- Losing the key forces an uninstall, so the key needs a safe copy.
- Updates do not arrive by themselves. Each one is installed by hand.

## Alternatives considered

These were added with this record. No comparison was written down when the choice was made.

- Google Play would deliver updates automatically, but needs a developer account and a review.
- The debug key needs no setup, but differs on every computer that builds the app.

## Related requirements

- [REQ-0008: Never lose or corrupt tracked times](../requirements/REQ-0008-keep-tracked-times.md)
