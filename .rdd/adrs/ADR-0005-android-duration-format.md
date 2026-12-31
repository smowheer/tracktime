# ADR-0005: Show durations in Android's own format

## Status

Accepted by Smowheer on 2026-12-31

## Context

The home screen counts a running timer with Android's built-in counter (see
[ADR-0003](ADR-0003-launcher-counts-time.md)). It writes 45:10, and from one hour on 1:45:10. The app can
only put a fixed text in front of it.

The owner first asked for hh:mm:ss everywhere, such as 00:45:10. On 2026-12-31 they saw the code this
needs and decided against it.

## Decision

Show every duration, stopped or running, on the widget and in the app, in the format of Android's
counter. Do not enforce hh:mm:ss: keeping the app simple matters more than this matter of taste.

## Consequences

- A duration gains an hours digit when it reaches one hour, and another at ten hours.
- Stopped and running times look the same, so starting a timer does not change the format.
- The app needs no exact alarm and no permission for its format.

## Alternatives considered

- Always hh:mm:ss: built for version 0.7 and rejected by the owner. The zeros in front of the counter
  have to change at 1 and 10 hours, which took about 25 more lines, an alarm set to the second, and
  Android's exact alarm permission.
- Covering the changing digits with other text would need no alarm, but could break with another font on
  the phone.
- Counting every second in the app itself would allow any format, but needs a permanent notification and
  uses battery.

## Related requirements

- [REQ-0006: Show seconds everywhere](../requirements/REQ-0006-show-seconds.md)
- [REQ-0004: Fit the widget in 3x1 cells](../requirements/REQ-0004-compact-widget.md)
