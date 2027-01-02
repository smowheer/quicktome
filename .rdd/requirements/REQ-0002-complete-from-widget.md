# REQ-0002: Mark a to-do as done from the widget

Smowheer can set a to-do to done in the widget, for example a small task such as
putting out the trash in the evening. As in Orgzly, a done item is not removed: it
stays in its notebook until Smowheer deletes it by hand. It no longer shows in the
widget.

## Status

Approved by Smowheer on 2027-01-02

## Goal

- [G-0003: Do the most common things from a widget](../goals/G-0003-act-from-widget.md)

## Acceptance criteria

- AC-1: Today's to-dos are listed in the widget.
- AC-2: A to-do can be set to done in the widget without opening the to-do or the
  app.
- AC-3: A to-do set to done in the widget is also done in the app.
- AC-4: A to-do set to done stays in the notebook it was in, marked as done, until
  Smowheer deletes it.
- AC-5: A to-do set to done is no longer shown in the widget.

## Verification

- AC-1: Test `lists_todays_todos` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
- AC-2: Test `done_completes_without_opening_the_app` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
- AC-3: Test `done_completes_without_opening_the_app` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
- AC-4: Test `done_note_stays_in_its_notebook` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
- AC-5: Test `done_completes_without_opening_the_app` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
