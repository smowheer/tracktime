# ADR-0002: Store times as text in the app's preferences

## Status

Accepted by Smowheer on 2026-12-31

## Context

The app stores two names, a few settings, the running timer, and a list of entries. A button press has
to save reliably, even when Android closes the app right after it.

This record was written on 2026-12-31, after the fact, from the code and its history.

## Decision

Keep everything in one Android preferences file. Entries are lines of text with the employer, start,
and end. Every change is written at once, before the press counts as handled.

## Consequences

- Stopping one timer and starting the other is saved in a single step.
- The whole list is read and rewritten on every change. That is fine for years of a few entries a day,
  but not for large amounts of data.
- The text format has to stay readable for later versions. In version 0.1 a trailing line break made
  the app crash after a restart.
- A third employer or notes per entry would be a reason to look at this again.

## Alternatives considered

These were added with this record. No comparison was written down when the choice was made.

- A database handles more data and queries, but needs more code or a library for one short list.

## Related requirements

- [REQ-0002: Run only one timer at a time](../requirements/REQ-0002-one-timer-at-a-time.md)
- [REQ-0008: Never lose or corrupt tracked times](../requirements/REQ-0008-keep-tracked-times.md)
