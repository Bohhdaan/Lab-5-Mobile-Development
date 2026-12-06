package com.roam.app.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class Destination(
    val id: String,
    val city: String,
    val country: String,
    val category: String,
    val mood: String,
    val shortText: String,
    val description: String,
    val imageUrl: String,
    val bestTime: String,
    val language: String,
    val currency: String,
    val places: List<String>,
    val notes: String
)

data class Trip(
    val id: Long,
    val name: String,
    val city: String,
    val country: String,
    val startDate: String, // stored as "yyyy-MM-dd"
    val endDate: String,
    val budget: Double,
    val description: String,
    val imageUrl: String,
    val notes: String = ""
) {
    val start: LocalDate get() = LocalDate.parse(startDate)
    val end: LocalDate get() = LocalDate.parse(endDate)

    val days: Int get() = ChronoUnit.DAYS.between(start, end).toInt() + 1

    val status: String
        get() {
            val today = LocalDate.now()
            return when {
                today.isBefore(start) -> "Upcoming"
                today.isAfter(end) -> "Completed"
                else -> "Ongoing"
            }
        }

    val isPast: Boolean get() = LocalDate.now().isAfter(end)
}

data class TripActivity(
    val id: Long,
    val tripId: Long,
    val day: Int, // 1 = first day of the trip
    val time: String, // "HH:mm"
    val title: String,
    val location: String,
    val notes: String
)

data class PackingItem(
    val id: Long,
    val tripId: Long,
    val name: String,
    val category: String,
    val packed: Boolean
)

data class Expense(
    val id: Long,
    val tripId: Long,
    val amount: Double,
    val category: String,
    val description: String,
    val date: String
)

data class JournalEntry(
    val id: Long,
    val tripId: Long?,
    val title: String,
    val text: String,
    val date: String,
    val photoUrl: String
)

val packingCategories = listOf("Documents", "Clothes", "Electronics", "Toiletries", "Essentials")

val expenseCategories = listOf("Accommodation", "Food", "Transport", "Activities", "Shopping", "Other")

val exploreCategories = listOf("City", "Nature", "Beach", "Culture", "Weekend")
