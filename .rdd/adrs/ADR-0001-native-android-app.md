# ADR-0001: Build a native Android app without extra libraries

## Status

Accepted by Smowheer on 2026-12-31

## Context

Tracking has to work with one press on an Android home screen, which needs a real widget. The app is
small and has to stay easy to maintain.

This record was written on 2026-12-31, after the fact, from the code and its history.

## Decision

Write the app in Kotlin with Android's own widget and screen classes. Use no libraries in the app
itself, only for tests. Support Android 8.0 and later.

## Consequences

- The app stays small, and there are no app libraries to update.
- Android's widget classes allow only simple layouts, which limits the design.
- It does not run on iPhones.

## Alternatives considered

These were added with this record. No comparison was written down when the choice was made.

- Jetpack Glance and Compose make layouts shorter to write, but add libraries for two small screens.
- A cross-platform framework would still need native code for the widget.

## Related requirements

- [REQ-0001: Start and stop with the same button](../requirements/REQ-0001-one-button-start-stop.md)
- [REQ-0004: Fit the widget in 3x1 cells](../requirements/REQ-0004-compact-widget.md)
