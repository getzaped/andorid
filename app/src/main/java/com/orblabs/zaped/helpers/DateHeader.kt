package com.orblabs.zaped.helpers

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Header strings for a calendar date: the big title and the subtitle above it. */
internal data class DateHeader(
    val title: String,
    val subtitle: String,
)

/** "Thursday, Nov 12" — full weekday, short month, day of month. */
private val subtitleFormat = DateTimeFormatter.ofPattern("EEEE, MMM d")

private val weekdayFormat = DateTimeFormatter.ofPattern("EEEE")

/**
 * Header for [date] — "Today" when it is the current day, otherwise the
 * weekday name ("Monday").
 */
internal fun dateHeader(
    date: LocalDate,
    today: LocalDate = LocalDate.now(),
): DateHeader = DateHeader(
    title = if (date == today) "Today" else date.format(weekdayFormat),
    subtitle = date.format(subtitleFormat),
)
