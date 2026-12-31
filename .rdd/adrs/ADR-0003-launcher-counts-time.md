# ADR-0003: Let the home screen count the running time

## Status

Accepted by Smowheer on 2026-12-31

## Context

A running timer has to count every second, possibly for hours. Android closes apps in the background
and limits how often a widget may be updated.

This record was written on 2026-12-31, after the fact, from the code and its history.

## Decision

Save only the start time, and give the widget Android's built-in counter, which the home screen
advances by itself. Redraw the widget on a press, a change in the app, a clock change, a phone
restart, and at midnight.

## Consequences

- Tracking uses no battery in the background and needs no permanent notification.
- A timer keeps its start time when Android closes the app.
- After midnight the widget can be up to 10 minutes late, because an exact alarm needs a permission. A
  timer that is stopped at midnight still has to be saved with midnight as its end.

## Alternatives considered

These were added with this record. No comparison was written down when the choice was made.

- A background service could update the widget itself, but uses battery and has to show a notification.

## Related requirements

- [REQ-0001: Start and stop with the same button](../requirements/REQ-0001-one-button-start-stop.md)
- [REQ-0003: Show today's totals on the widget](../requirements/REQ-0003-todays-totals.md)
- [REQ-0010: Stop a running timer at midnight](../requirements/REQ-0010-stop-at-midnight.md)
- [REQ-0008: Never lose or corrupt tracked times](../requirements/REQ-0008-keep-tracked-times.md)
