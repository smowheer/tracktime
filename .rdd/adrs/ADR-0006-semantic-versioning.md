# ADR-0006: Use semantic version numbers

## Status

Proposed

## Context

Versions 0.1 to 0.16 counted up by one for each APK, so the number did not tell what kind of change an
update brings. On 2027-01-02 the owner asked for semantic versioning.

[Semantic versioning](https://semver.org) describes changes to an interface that other software uses.
This app has none, so the three numbers need a meaning for the person who installs it.

## Decision

Name versions MAJOR.MINOR.PATCH, starting with 1.0.0. Each APK that is handed out raises one number and
sets the numbers after it to 0:

- MAJOR: updating takes more than installing the APK, such as setting something up again.
- MINOR: something in the app is new, changed or removed.
- PATCH: only mistakes are fixed.

Android's version code stays a plain counter that goes up by one with each APK.

## Consequences

- The version in the settings tells whether an update brings something new or only fixes.
- Someone has to choose the number for each APK. Nothing checks the choice.

## Alternatives considered

- Starting at 0.17.0 would mark the app as unfinished, but it is already in use.
- Counting on with 0.17 needs no choice, but says nothing about the change.

## Related requirements

- [REQ-0013: Show the app version](../requirements/REQ-0013-show-version.md)
- [REQ-0008: Never lose or corrupt tracked times](../requirements/REQ-0008-keep-tracked-times.md)
