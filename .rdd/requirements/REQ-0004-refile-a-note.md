# REQ-0004: Refile a note

Smowheer can go over the inbox at a later time and move each note to the notebook
where it belongs, for example an app idea to the projects notebook.

## Status

Approved by Smowheer on 2027-01-02

## Goal

- [G-0002: Organizing notes feels really good](../goals/G-0002-organize-with-ease.md)

## Acceptance criteria

- AC-1: A note can be moved from the inbox to another notebook, and is then found
  there and no longer in the inbox.
- AC-2: Smowheer finds refiling a note extremely quick and says it feels really
  good.

## Verification

- AC-1: Test `refiles_from_the_inbox_and_can_undo_it` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
- AC-2: Unverified: Smowheer has not tried it on the phone yet.
