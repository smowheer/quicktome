package io.github.smowheer.quicktome

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.MonthDay
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * When a routine comes back. Each rule names its own fixed day, so the day never
 * depends on when the routine was completed or moved to for once.
 */
sealed interface Repeat {
    /** The first day on or after [date] that the rule names. */
    fun onOrAfter(date: LocalDate): LocalDate

    fun encode(): String

    fun label(): String

    data object Daily : Repeat {
        override fun onOrAfter(date: LocalDate) = date
        override fun encode() = "D"
        override fun label() = "Every day"
    }

    /** One weekday is a weekly routine; several are, for example, Mon, Wed and Fri. */
    data class Weekdays(val days: Set<DayOfWeek>) : Repeat {
        init {
            require(days.isNotEmpty())
        }

        override fun onOrAfter(date: LocalDate) =
            (0L..6L).map(date::plusDays).first { it.dayOfWeek in days }

        override fun encode() = "W:" + days.sorted().joinToString(",") { it.value.toString() }

        override fun label() = "Every " +
            days.sorted().joinToString(", ") { it.getDisplayName(TextStyle.SHORT, Locale.ENGLISH) }
    }

    /** Falls back to the last day of months that are too short for [day]. */
    data class Monthly(val day: Int) : Repeat {
        override fun onOrAfter(date: LocalDate): LocalDate {
            val month = YearMonth.from(date)
            val candidate = dayIn(month)
            return if (candidate < date) dayIn(month.plusMonths(1)) else candidate
        }

        private fun dayIn(month: YearMonth) = month.atDay(minOf(day, month.lengthOfMonth()))

        override fun encode() = "M:$day"
        override fun label() = "Every month on day $day"
    }

    /** 29 February falls back to the 28th in other years. */
    data class Yearly(val monthDay: MonthDay) : Repeat {
        override fun onOrAfter(date: LocalDate): LocalDate {
            val candidate = monthDay.atYear(date.year)
            return if (candidate < date) monthDay.atYear(date.year + 1) else candidate
        }

        override fun encode() = "Y:${monthDay.monthValue}-${monthDay.dayOfMonth}"

        override fun label() = "Every year on ${monthDay.dayOfMonth} " +
            monthDay.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
    }

    companion object {
        fun decode(code: String): Repeat {
            val value = code.substringAfter(':')
            return when (code.first()) {
                'D' -> Daily
                'W' -> Weekdays(value.split(",").map { DayOfWeek.of(it.toInt()) }.toSet())
                'M' -> Monthly(value.toInt())
                'Y' -> value.split("-").let { (m, d) -> Yearly(MonthDay.of(m.toInt(), d.toInt())) }
                else -> error("Unknown repeat rule: $code")
            }
        }
    }
}

/**
 * The next due date of a routine that was due on [due] and completed on
 * [completed]: the next day of the rule still to come. Missed days are skipped.
 */
fun Repeat.nextDue(due: LocalDate, completed: LocalDate): LocalDate =
    onOrAfter(maxOf(due, completed).plusDays(1))
