# REQ-0004: Refile a note

Smowheer can go over the inbox at a later time and move each note to the notebook
where it belongs, for example an app idea to the projects notebook. New and refiled
notes both go on top of their notebook. In Orgzly, new notes could be set to go on
top, but refiled ones always went to the bottom, which is a big annoyance.

## Status

Proposed

## Goal

- [G-0002: Organizing notes feels really good](../goals/G-0002-organize-with-ease.md)

## Acceptance criteria

- AC-1: A note can be moved from the inbox to another notebook, and is then found
  there and no longer in the inbox.
- AC-2: Smowheer finds refiling a note extremely quick and says it feels really
  good.
- AC-3: A note moved to another notebook is on top of the to-dos there, whatever its
  age.
- AC-4: A new note is on top of the to-dos in its notebook.

## Verification

- AC-1: Test `refiles_from_the_inbox_and_can_undo_it` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
- AC-2: Unverified: Smowheer has not tried it on the phone yet.
- AC-3: Test `new_and_refiled_notes_go_on_top_of_their_notebook` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
- AC-4: Test `new_and_refiled_notes_go_on_top_of_their_notebook` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
