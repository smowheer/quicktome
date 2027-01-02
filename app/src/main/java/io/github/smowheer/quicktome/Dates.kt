package io.github.smowheer.quicktome

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** The dates offered with one tap count from the current day, not from a note's old date. */
fun tomorrow(today: LocalDate = LocalDate.now()): LocalDate = today.plusDays(1)

fun nextWeek(today: LocalDate = LocalDate.now()): LocalDate = today.plusWeeks(1)

private val sameYear = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)
private val otherYear = DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.ENGLISH)

fun LocalDate?.label(today: LocalDate = LocalDate.now()): String = when {
    this == null -> "No date"
    this == today -> "Today"
    this == today.plusDays(1) -> "Tomorrow"
    this == today.minusDays(1) -> "Yesterday"
    year == today.year -> format(sameYear)
    else -> format(otherYear)
}
