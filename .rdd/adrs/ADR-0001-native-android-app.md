# ADR-0001: Native Android app with SQLite

## Status

Accepted by Smowheer on 2027-01-02

## Context

Taking a note must be extremely quick, also when the app is not running, and the
most common things must work in a home screen widget. The only device is one
Android phone. The app has to stay slim.

## Decision

- Write a native app in Kotlin for Android 12 and later.
- Keep notes on the phone in one SQLite database, accessed directly.
- Build the capture screen with plain Android views, and the other screens with
  Jetpack Compose.
- Build the widget with Android's own widget layouts. Done and the one-tap dates
  work by messages to the app in the background, so no screen opens.

## Consequences

- The capture screen does not have to load Compose, which shortens its start.
- There are few dependencies, and the installed app is small.
- Notes exist only on the phone. There is no sync. Android's own backup covers
  the app's data if it is turned on for the phone.
- A change to the database layout needs a hand-written upgrade step.
- Phones with Android 11 or earlier can not run the app.

## Alternatives considered

- A web app: can not offer a home screen widget.
- Cross-platform frameworks such as Flutter: slower to start, and the widget would
  have to be native anyway.
- Org files, as Orgzly uses: full org mode is out of scope, and every change would
  rewrite a file.
- Jetpack Glance for the widget and Room for the database: more dependencies, for
  two small layouts and two tables.

## Related artifacts

- [G-0004: A slimmer alternative to Orgzly](../goals/G-0004-stay-slim.md)
- [REQ-0001: Capture a note from the widget](../requirements/REQ-0001-capture-from-widget.md)
- [REQ-0005: Run on an Android phone](../requirements/REQ-0005-run-on-android-phone.md)
