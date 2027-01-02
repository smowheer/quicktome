# REQ-0006: Keep notes in notebooks

Smowheer keeps notes in several notebooks for different topics, for example a
projects notebook for programming ideas. One of them is the inbox, an idea taken
from Getting Things Done, where new notes wait until Smowheer goes over them.

## Status

Approved by Smowheer on 2027-01-02

## Goal

- [G-0002: Organizing notes feels really good](../goals/G-0002-organize-with-ease.md)

## Acceptance criteria

- AC-1: Smowheer can create several notebooks and give each one a name.
- AC-2: An inbox notebook is there from the start, without setting it up.
- AC-3: Opening a notebook shows the notes in it.
- AC-4: Smowheer can delete a note by hand, including one that is marked as done.

## Verification

- AC-1: Test `several_notebooks_can_be_created_and_named` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
- AC-2: Test `inbox_is_there_from_the_start` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
- AC-3: Test `opening_a_notebook_shows_its_notes` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
- AC-4: Test `done_note_can_be_deleted_by_hand` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
