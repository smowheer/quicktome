# REQ-0008: Back up notes, preferably as plain text

Smowheer can make a backup of the notes, preferably in plain text. Smowheer asked
for this on 2027-01-02 as a later step, once the app has taken more shape. It is
not to be built yet.

As an example of how it works today, Smowheer named Orgzly, which syncs on demand to
Smowheer's Dropbox.

## Status

Proposed

## Goal

- [G-0004: A slimmer alternative to Orgzly](../goals/G-0004-stay-slim.md)

## Acceptance criteria

- AC-1: Smowheer can save a backup that holds the notes of all notebooks.
- AC-2: The backup can be read without quicktome, as plain text.

## Out of scope

- Bringing changes made to the backup files back into quicktome. Smowheer expects a
  one-way backup to be enough (2027-01-02).

## Open questions

- Is starting a backup by hand enough, as in Orgzly, or should it also run by itself?
- Should it go to Dropbox, as in Orgzly, or somewhere else?
- Should quicktome be able to restore notes from it?

## Verification

- AC-1: Unverified: planned for later, nothing has been built yet.
- AC-2: Unverified: planned for later, nothing has been built yet.
