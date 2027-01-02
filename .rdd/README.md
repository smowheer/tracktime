# RDD artifacts

This directory is the source of truth for this repository's goals,
requirements, and significant architecture decisions. Keep artifacts specific
to this project; do not copy example artifacts from the RDD metamodel project.

## Layout

- `goals/`: desired outcomes and why they matter.
- `requirements/`: functional behavior and project constraints.
- `adrs/`: significant technical decisions and their trade-offs.
- `templates/`: starting formats for new artifacts.

## Conventions

[MODEL.md](MODEL.md) defines the artifact format, and [WORKFLOW.md](WORKFLOW.md)
how work moves from a request to a verified change. Update the index below when
adding an artifact, and keep language- or platform-specific practices in project
documentation.

In this repository the check does not run on pull requests, because GitHub never
assigned a runner to an earlier check and the owner had it removed. Run
`sh .rdd/check.sh` before every push. An RDD upgrade installs
`.github/workflows/rdd.yml` again; leave it out unless the owner wants it.

## Goals

- [G-0001: Track work time for two employers without effort](goals/G-0001-effortless-time-tracking.md)

## Requirements

- [REQ-0001: Start and stop with the same button](requirements/REQ-0001-one-button-start-stop.md)
- [REQ-0002: Run only one timer at a time](requirements/REQ-0002-one-timer-at-a-time.md)
- [REQ-0003: Show today's totals on the widget](requirements/REQ-0003-todays-totals.md)
- [REQ-0004: Fit the widget in 3x1 cells](requirements/REQ-0004-compact-widget.md)
- [REQ-0005: Correct tracked times](requirements/REQ-0005-correct-entries.md)
- [REQ-0006: Show seconds everywhere](requirements/REQ-0006-show-seconds.md)
- [REQ-0007: Offer basic settings](requirements/REQ-0007-basic-settings.md)
- [REQ-0008: Never lose or corrupt tracked times](requirements/REQ-0008-keep-tracked-times.md)
- [REQ-0009: Keep the app offline](requirements/REQ-0009-app-stays-offline.md)
- [REQ-0010: Stop a running timer at midnight](requirements/REQ-0010-stop-at-midnight.md)
- [REQ-0011: Summarize each day in the history](requirements/REQ-0011-history-by-day.md)
- [REQ-0012: Delete several entries at once](requirements/REQ-0012-delete-several-entries.md)
- [REQ-0013: Show the app version](requirements/REQ-0013-show-version.md)

## ADRs

- [ADR-0001: Build a native Android app without extra libraries](adrs/ADR-0001-native-android-app.md)
- [ADR-0002: Store times as text in the app's preferences](adrs/ADR-0002-preferences-storage.md)
- [ADR-0003: Let the home screen count the running time](adrs/ADR-0003-launcher-counts-time.md)
- [ADR-0004: Hand out APK files signed with one fixed key](adrs/ADR-0004-signed-apk-releases.md)
- [ADR-0005: Show durations in Android's own format](adrs/ADR-0005-android-duration-format.md)
- [ADR-0006: Use semantic version numbers](adrs/ADR-0006-semantic-versioning.md)
