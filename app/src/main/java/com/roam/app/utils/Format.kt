package com.roam.app.utils

import com.roam.app.data.Trip
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val longFormat = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)
private val shortFormat = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private val dayFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)

fun formatDate(date: String): String = LocalDate.parse(date).format(longFormat)

fun formatShort(date: LocalDate): String = date.format(shortFormat)

fun formatDay(date: LocalDate): String = date.format(dayFormat)

fun tripDates(trip: Trip): String {
    return if (trip.start.year == trip.end.year) {
        "${formatShort(trip.start)} – ${formatShort(trip.end)} ${trip.end.year}"
    } else {
        "${formatShort(trip.start)} ${trip.start.year} – ${formatShort(trip.end)} ${trip.end.year}"
    }
}

fun daysUntil(date: LocalDate): Long = ChronoUnit.DAYS.between(LocalDate.now(), date)

fun countdownText(trip: Trip): String {
    val days = daysUntil(trip.start)
    return when {
        days > 1 -> "$days days to go"
        days == 1L -> "Tomorrow!"
        days == 0L -> "Today!"
        trip.isPast -> "Finished"
        else -> "On the road"
    }
}

fun formatPln(amount: Double): String {
    val text = if (amount % 1.0 == 0.0) {
        String.format(Locale.US, "%,.0f", amount)
    } else {
        String.format(Locale.US, "%,.2f", amount)
    }
    return text.replace(",", " ") + " PLN"
}

// The Material DatePicker works with UTC milliseconds
fun dateToMillis(date: String): Long =
    LocalDate.parse(date).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun millisToDate(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

fun isValidTime(time: String): Boolean = Regex("^([01]\\d|2[0-3]):[0-5]\\d$").matches(time)
