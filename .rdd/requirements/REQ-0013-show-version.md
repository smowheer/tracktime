# REQ-0013: Show the app version

The app shall show which version is installed, so that the user can tell whether a new APK is running.

## Status

Approved by Smowheer on 2027-01-02

## Goal

[G-0001: Track work time for two employers without effort](../goals/G-0001-effortless-time-tracking.md)

## Acceptance criteria

- AC-1: The settings screen shows the version name of the installed app, such as "Version 0.14".

## Verification

- AC-1: Test `settings show the installed version` in [app tests](../../app/src/test/java/io/github/smowheer/tracktime/MainActivityTest.kt)
