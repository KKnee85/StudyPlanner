package com.swe.studyplanner.ui

import com.swe.studyplanner.model.ClassMeeting
import com.swe.studyplanner.model.Course
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth

fun Month.label(): String = name.lowercase().replaceFirstChar { it.uppercase() }

fun Month.shortLabel(): String = label().take(3)

fun DayOfWeek.shortLabel(): String = name.take(3).lowercase().replaceFirstChar { it.uppercaseChar() }

fun ClassMeeting.timeAndRoomLabel(): String = "$start–$end" +
    (room?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: "")

fun Course.scheduleLabel(): String = schedule.joinToString(" · ") { meeting ->
    "${meeting.dayOfWeek.shortLabel()} ${meeting.timeAndRoomLabel()}"
}.ifEmpty { "No meetings scheduled" }

/** "Monday, November 10" */
fun LocalDate.longLabel(): String =
    "${dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }}, ${month.label()} $day"

/** "Nov 10" */
fun LocalDate.shortLabel(): String = "${month.shortLabel()} $day"

/** "November 2026" */
fun YearMonth.label(): String = "${month.label()} $year"

fun LocalDate.isSameDay(other: LocalDate): Boolean = this == other
