# ADR-0003: Let the home screen count the running time

## Status

Proposed

## Context

A running timer has to count every second, possibly for hours. Android closes apps in the background
and limits how often a widget may be updated.

This record was written on 2026-12-31, after the fact, from the code and its history.

## Decision

Save only the start time, and give the widget Android's built-in counter, which the home screen
advances by itself. Redraw the widget on a press, a change in the app, a clock change, a phone
restart, at midnight, and when a running time reaches 1 or 10 hours.

## Consequences

- Tracking uses no battery in the background and needs no permanent notification.
- A timer keeps its start time when Android closes the app.
- Android's counter leaves out leading zeros. The widget adds them, and has to change them at 1 and 10
  hours. For that the app uses Android's exact alarms, a permission that is granted without asking.
- When the phone sleeps, the redraw waits until it wakes. A timer that is stopped at midnight still has
  to be saved with midnight as its end.

## Alternatives considered

These were added with this record. No comparison was written down when the choice was made.

- A background service could update the widget itself, but uses battery and has to show a notification.

## Related requirements

- [REQ-0001: Start and stop with the same button](../requirements/REQ-0001-one-button-start-stop.md)
- [REQ-0003: Show today's totals on the widget](../requirements/REQ-0003-todays-totals.md)
- [REQ-0010: Stop a running timer at midnight](../requirements/REQ-0010-stop-at-midnight.md)
- [REQ-0008: Never lose or corrupt tracked times](../requirements/REQ-0008-keep-tracked-times.md)
