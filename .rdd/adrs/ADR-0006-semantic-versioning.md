# ADR-0006: Use semantic version numbers

## Status

Proposed

## Context

Versions 0.1 to 0.16 counted up by one for each APK, so the number did not tell what kind of change an
update brings. On 2027-01-02 the owner asked for semantic versioning.

[Semantic versioning](https://semver.org) describes changes to an interface that other software uses.
This app has none, so the three numbers need a meaning for the person who installs it.

## Decision

Name versions MAJOR.MINOR.PATCH and stay below 1.0.0 while the app is not settled, continuing with
0.17.0. Each APK that is handed out raises one number:

- MINOR: something in the app is new, changed or removed. PATCH goes back to 0.
- PATCH: only mistakes are fixed.

The version becomes 1.0.0 when the owner says the app is settled. What raises MAJOR after that is decided
then.

Android's version code stays a plain counter that goes up by one with each APK.

## Consequences

- The version in the settings tells whether an update brings something new or only fixes.
- Someone has to choose the number for each APK. Nothing checks the choice.

## Alternatives considered

- Starting at 1.0.0 would fit an app that is already in use, but the owner does not consider it settled.
- Counting on with two numbers needs no choice, but says nothing about the change.

## Related requirements

- [REQ-0013: Show the app version](../requirements/REQ-0013-show-version.md)
- [REQ-0008: Never lose or corrupt tracked times](../requirements/REQ-0008-keep-tracked-times.md)
