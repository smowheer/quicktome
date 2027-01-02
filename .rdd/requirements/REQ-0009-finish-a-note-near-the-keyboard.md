# REQ-0009: Finish a note next to the keyboard

Smowheer can finish writing a note without reaching to the top of the screen. In
Orgzly, a note that also has content can only be saved with a checkmark at the
top, far away from the keyboard. Smowheer does not want that.

## Status

Proposed

## Goal

- [G-0001: Capture any thought extremely quickly](../goals/G-0001-capture-quickly.md)
- [G-0004: A slimmer alternative to Orgzly](../goals/G-0004-stay-slim.md)

## Acceptance criteria

- AC-1: While a new note is being typed, the button that saves it is directly above
  the keyboard, also when the note has many lines.
- AC-2: While an existing note is being edited, a button that finishes it is directly
  above the keyboard, also when the note has many lines.

## Verification

- AC-1: Test `save_stays_above_the_keyboard_for_a_long_note` in [capture tests](../../app/src/test/java/io/github/smowheer/quicktome/CaptureActivityTest.kt)
- AC-2: Test `long_note_is_finished_with_the_button_at_the_bottom` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
