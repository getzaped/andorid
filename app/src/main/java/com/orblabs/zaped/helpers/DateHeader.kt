package com.orblabs.zaped.helpers

import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Header strings for a calendar date. */
internal data class DateHeader(
    val title: String,
    val subtitle: String = "",
)

private val monthFormat = DateTimeFormatter.ofPattern("MMMM")

/**
 * Header for [date] — displays the month only.
 */
internal fun dateHeader(
    date: LocalDate,
): DateHeader = DateHeader(
    title = date.format(monthFormat),
    subtitle = "",
)
