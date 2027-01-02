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

## Goals

- [G-0001: Capture any thought extremely quickly](goals/G-0001-capture-quickly.md)
- [G-0002: Organizing notes feels really good](goals/G-0002-organize-with-ease.md)
- [G-0003: Do the most common things from a widget](goals/G-0003-act-from-widget.md)
- [G-0004: A slimmer alternative to Orgzly](goals/G-0004-stay-slim.md)

## Requirements

- [REQ-0001: Capture a note from the widget](requirements/REQ-0001-capture-from-widget.md)
- [REQ-0002: Mark a to-do as done from the widget](requirements/REQ-0002-complete-from-widget.md)
- [REQ-0003: Reschedule a to-do from the widget](requirements/REQ-0003-reschedule-from-widget.md)
- [REQ-0004: Refile a note](requirements/REQ-0004-refile-a-note.md)
- [REQ-0005: Run on an Android phone](requirements/REQ-0005-run-on-android-phone.md)
- [REQ-0006: Keep notes in notebooks](requirements/REQ-0006-keep-notes-in-notebooks.md)
- [REQ-0007: Routine tasks keep their fixed day](requirements/REQ-0007-routines-keep-their-day.md)
- [REQ-0008: Back up notes, preferably as plain text](requirements/REQ-0008-back-up-in-plain-text.md)
- [REQ-0009: Finish a note next to the keyboard](requirements/REQ-0009-finish-a-note-near-the-keyboard.md)

## ADRs

- [ADR-0001: Native Android app with SQLite](adrs/ADR-0001-native-android-app.md)
