# REQ-0003: Reschedule a to-do from the widget

Smowheer can move a to-do to another day from the widget without the detour
Orgzly requires today: click on the to-do, go into it, then change the date.

## Status

Approved by Smowheer on 2027-01-02

## Goal

- [G-0003: Do the most common things from a widget](../goals/G-0003-act-from-widget.md)

## Acceptance criteria

- AC-1: A to-do's date can be changed starting from the widget, without going into
  the to-do first.
- AC-2: A to-do moved to a later day no longer appears among today's to-dos in the
  widget.
- AC-3: Smowheer finds rescheduling from the widget quick and not cumbersome on
  their phone.
- AC-4: Tomorrow is offered as a new date with one tap, and means the day after the
  current day, whatever the to-do's old date was.
- AC-5: Next week is offered as a new date with one tap.
- AC-6: Any other date can be chosen with a date picker.

## Verification

- AC-1: Test `tomorrow_counts_from_today_also_for_an_overdue_todo` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
- AC-2: Test `tomorrow_counts_from_today_also_for_an_overdue_todo` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
- AC-3: Unverified: Smowheer has not tried it on the phone yet.
- AC-4: Test `tomorrow_counts_from_today_also_for_an_overdue_todo` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
- AC-5: Test `next_week_is_seven_days_from_today` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
- AC-6: Test `any_other_date_can_be_picked` in [widget tests](../../app/src/test/java/io/github/smowheer/quicktome/TodayWidgetTest.kt)
