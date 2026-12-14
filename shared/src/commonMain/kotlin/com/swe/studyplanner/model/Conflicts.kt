package com.swe.studyplanner.model

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

fun String.toMinutes(): Int {
    val (h, m) = split(":")
    return h.toInt() * 60 + m.toInt()
}

fun overlaps(aStart: String, aEnd: String, bStart: String, bEnd: String): Boolean = aStart.toMinutes() < bEnd.toMinutes() && bStart.toMinutes() < aEnd.toMinutes()

fun StudyBlock.occursOnDay(day: LocalDate): Boolean {
    val diff = (day.toEpochDays() - date.toEpochDays()).toLong()
    if (diff < 0) return false
    return when (repeat) {
        "Weekly" -> diff % 7L == 0L
        "Bi-weekly" -> diff % 14L == 0L
        else -> diff == 0L
    }
}