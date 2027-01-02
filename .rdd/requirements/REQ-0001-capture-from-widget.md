# REQ-0001: Capture a note from the widget

Smowheer can start taking a note directly from the widget and write down a
thought without first deciding what it is or where it belongs. The note lands in
the inbox by default and starts as a to-do. A scheduled date is optional for a
note; a new note is scheduled for today by default, as Smowheer has it in Orgzly,
so that it shows up in today's list and still asks for a decision.

## Status

Approved by Smowheer on 2027-01-02

## Goal

- [G-0001: Capture any thought extremely quickly](../goals/G-0001-capture-quickly.md)
- [G-0003: Do the most common things from a widget](../goals/G-0003-act-from-widget.md)

## Acceptance criteria

- AC-1: Starting a new note from the widget opens a place to type, without going
  through other screens first.
- AC-2: A note can be saved with only its text, without choosing a type, date or
  place.
- AC-3: A saved note is still there after the app is closed and opened again.
- AC-4: Smowheer finds taking a note this way extremely quick on their phone.
- AC-5: A new note lands in the inbox notebook unless Smowheer chooses otherwise.
- AC-6: A new note starts in the to-do state.
- AC-7: A new note is scheduled for today unless Smowheer chooses otherwise, and
  appears among today's to-dos.
- AC-8: The scheduled date of a note can be removed, so that it has none.

## Verification

- AC-1: Test `new_note_button_opens_the_capture_screen_directly` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
- AC-1: Test `opens_ready_to_type` in [capture tests](../../app/src/test/java/io/github/smowheer/quicktome/CaptureActivityTest.kt)
- AC-2: Test `saves_with_only_text` in [capture tests](../../app/src/test/java/io/github/smowheer/quicktome/CaptureActivityTest.kt)
- AC-3: Test `note_survives_closing_the_app` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
- AC-4: Unverified: Smowheer has not tried it on the phone yet.
- AC-5: Test `new_note_is_an_open_todo_in_the_inbox_for_today` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
- AC-5: Test `another_notebook_and_no_date_can_be_chosen` in [capture tests](../../app/src/test/java/io/github/smowheer/quicktome/CaptureActivityTest.kt)
- AC-6: Test `new_note_is_an_open_todo_in_the_inbox_for_today` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
- AC-7: Test `new_note_is_an_open_todo_in_the_inbox_for_today` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
- AC-7: Test `another_notebook_and_no_date_can_be_chosen` in [capture tests](../../app/src/test/java/io/github/smowheer/quicktome/CaptureActivityTest.kt)
- AC-8: Test `date_can_be_removed` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
