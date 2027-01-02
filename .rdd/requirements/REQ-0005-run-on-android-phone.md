# REQ-0005: Run on an Android phone

quicktome runs on an Android phone. That is the only device it has to support for
now. Smowheer's phone is a Samsung Galaxy S20 FE on the latest Android version
available for it. Smowheer can see in the app which version of quicktome is installed.

## Status

Proposed

## Goal

- [G-0004: A slimmer alternative to Orgzly](../goals/G-0004-stay-slim.md)

## Acceptance criteria

- AC-1: quicktome can be installed and started on Smowheer's Galaxy S20 FE.
- AC-2: The quicktome widget can be placed on the home screen of that phone.
- AC-3: The app shows the version of quicktome that is installed.

## Assumptions

- The latest version available for the Galaxy S20 FE is Android 13. This has not
  been confirmed on the phone itself.

## Verification

- AC-1: Unverified: it runs on a simulated Android 13 phone, but was not installed on the Galaxy S20 FE yet.
- AC-2: Unverified: it was placed on the home screen of a simulated Android 13 phone, but not on the Galaxy S20 FE yet.
- AC-3: Test `installed_version_is_shown` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
