# REQ-0007: Routine tasks keep their fixed day

A routine task comes back on its fixed day, whenever Smowheer completes it. For
example, a monthly task for the 1st that is completed on the 7th is next due on
the 1st of the following month. In Orgzly it moved to the 7th, which is one of
Smowheer's biggest annoyances.

## Status

Proposed

## Goal

- [G-0004: A slimmer alternative to Orgzly](../goals/G-0004-stay-slim.md)

## Acceptance criteria

- AC-1: A task can be set to repeat every month on a fixed day.
- AC-2: A monthly task due on the 1st and completed on the 7th is next due on the
  1st of the following month.
- AC-3: A monthly task due on the 1st and completed on the 1st is next due on the
  1st of the following month.

## Open questions

- Which other rhythms are needed besides monthly, for example daily, weekly or
  yearly?
- If a routine task is completed so late that its next day has already passed, is
  it enough that it comes back on the next fixed day still to come?
- Should notes have more states than to do and done, such as the routine and
  project states Smowheer has in Orgzly, or customizable ones? Smowheer has not
  decided.

## Verification

- AC-1: Unverified: nothing has been built yet.
- AC-2: Unverified: nothing has been built yet.
- AC-3: Unverified: nothing has been built yet.
