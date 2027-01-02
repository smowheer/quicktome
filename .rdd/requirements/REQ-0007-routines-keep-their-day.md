# REQ-0007: Routine tasks keep their fixed day

A routine task comes back on its fixed day, whenever Smowheer completes it. For
example, a monthly task for the 1st that is completed on the 7th is next due on
the 1st of the following month. In Orgzly it moved to the 7th, which is one of
Smowheer's biggest annoyances.

## Status

Approved by Smowheer on 2027-01-02

## Goal

- [G-0004: A slimmer alternative to Orgzly](../goals/G-0004-stay-slim.md)

## Acceptance criteria

- AC-1: A task can be set to repeat every month on a fixed day.
- AC-2: A monthly task due on the 1st and completed on the 7th is next due on the
  1st of the following month.
- AC-3: A monthly task due on the 1st and completed on the 1st is next due on the
  1st of the following month.
- AC-4: A monthly task due on 1 January and completed on 7 February is next due on
  1 March. The missed 1 February does not come back as an extra task.
- AC-5: A task can be set to repeat on chosen weekdays, for example Monday,
  Wednesday and Friday.
- AC-6: A task for Monday, Wednesday and Friday that is due on Monday and completed
  on Tuesday is next due on Wednesday.
- AC-7: A task can be set to repeat daily.
- AC-8: A task can be set to repeat weekly.
- AC-9: A task can be set to repeat yearly.

## Out of scope

- A separate state for routines or projects, for now. Notes have the states to do
  and done; a routine is a to-do that repeats.

## Verification

- AC-1: Test `can_repeat_monthly_on_a_fixed_day` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
- AC-2: Test `monthly_completed_late_stays_on_its_day` in [repeat tests](../../app/src/test/java/io/github/smowheer/quicktome/RepeatTest.kt)
- AC-2: Test `completed_routine_moves_on_to_its_next_day` in [note store tests](../../app/src/test/java/io/github/smowheer/quicktome/NoteStoreTest.kt)
- AC-3: Test `monthly_completed_on_time_is_due_next_month` in [repeat tests](../../app/src/test/java/io/github/smowheer/quicktome/RepeatTest.kt)
- AC-4: Test `monthly_completed_very_late_skips_missed_days` in [repeat tests](../../app/src/test/java/io/github/smowheer/quicktome/RepeatTest.kt)
- AC-5: Test `can_repeat_on_chosen_weekdays` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
- AC-6: Test `weekdays_completed_late_is_due_on_the_next_chosen_day` in [repeat tests](../../app/src/test/java/io/github/smowheer/quicktome/RepeatTest.kt)
- AC-7: Test `can_repeat_daily` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
- AC-7: Test `daily_is_due_the_day_after_completion` in [repeat tests](../../app/src/test/java/io/github/smowheer/quicktome/RepeatTest.kt)
- AC-8: Test `can_repeat_weekly` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
- AC-8: Test `weekly_keeps_its_weekday` in [repeat tests](../../app/src/test/java/io/github/smowheer/quicktome/RepeatTest.kt)
- AC-9: Test `can_repeat_yearly` in [app tests](../../app/src/test/java/io/github/smowheer/quicktome/AppTest.kt)
- AC-9: Test `yearly_keeps_its_date` in [repeat tests](../../app/src/test/java/io/github/smowheer/quicktome/RepeatTest.kt)
