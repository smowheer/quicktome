package io.github.smowheer.quicktome

import java.time.DayOfWeek.FRIDAY
import java.time.DayOfWeek.MONDAY
import java.time.DayOfWeek.WEDNESDAY
import java.time.LocalDate
import java.time.MonthDay
import org.junit.Assert.assertEquals
import org.junit.Test

class RepeatTest {
    private fun day(text: String) = LocalDate.parse(text)

    private fun assertNext(repeat: Repeat, due: String, completed: String, next: String) =
        assertEquals(day(next), repeat.nextDue(day(due), day(completed)))

    @Test
    fun monthly_completed_late_stays_on_its_day() =
        assertNext(Repeat.Monthly(1), due = "2027-01-01", completed = "2027-01-07", next = "2027-02-01")

    @Test
    fun monthly_completed_on_time_is_due_next_month() =
        assertNext(Repeat.Monthly(1), due = "2027-01-01", completed = "2027-01-01", next = "2027-02-01")

    @Test
    fun monthly_completed_very_late_skips_missed_days() =
        assertNext(Repeat.Monthly(1), due = "2027-01-01", completed = "2027-02-07", next = "2027-03-01")

    @Test
    fun completed_early_is_not_due_again_on_the_same_day() =
        assertNext(Repeat.Monthly(1), due = "2027-02-01", completed = "2027-01-28", next = "2027-03-01")

    @Test
    fun moved_once_still_returns_to_its_day() =
        assertNext(Repeat.Monthly(1), due = "2027-01-04", completed = "2027-01-04", next = "2027-02-01")

    @Test
    fun monthly_on_the_31st_survives_short_months() {
        assertNext(Repeat.Monthly(31), due = "2027-01-31", completed = "2027-01-31", next = "2027-02-28")
        assertNext(Repeat.Monthly(31), due = "2027-02-28", completed = "2027-02-28", next = "2027-03-31")
    }

    @Test
    fun weekdays_completed_late_is_due_on_the_next_chosen_day() {
        // 4 January 2027 is a Monday.
        val repeat = Repeat.Weekdays(setOf(MONDAY, WEDNESDAY, FRIDAY))
        assertNext(repeat, due = "2027-01-04", completed = "2027-01-05", next = "2027-01-06")
        assertNext(repeat, due = "2027-01-08", completed = "2027-01-08", next = "2027-01-11")
    }

    @Test
    fun daily_is_due_the_day_after_completion() =
        assertNext(Repeat.Daily, due = "2027-01-01", completed = "2027-01-03", next = "2027-01-04")

    @Test
    fun weekly_keeps_its_weekday() =
        assertNext(Repeat.Weekdays(setOf(MONDAY)), due = "2027-01-04", completed = "2027-01-07", next = "2027-01-11")

    @Test
    fun yearly_keeps_its_date() {
        val repeat = Repeat.Yearly(MonthDay.of(3, 15))
        assertNext(repeat, due = "2027-03-15", completed = "2027-04-02", next = "2028-03-15")
        val leapDay = Repeat.Yearly(MonthDay.of(2, 29))
        assertNext(leapDay, due = "2027-02-28", completed = "2027-02-28", next = "2028-02-29")
    }

    @Test
    fun rules_survive_storage() {
        listOf(
            Repeat.Daily,
            Repeat.Weekdays(setOf(MONDAY, WEDNESDAY, FRIDAY)),
            Repeat.Monthly(31),
            Repeat.Yearly(MonthDay.of(2, 29)),
        ).forEach { assertEquals(it, Repeat.decode(it.encode())) }
    }
}
