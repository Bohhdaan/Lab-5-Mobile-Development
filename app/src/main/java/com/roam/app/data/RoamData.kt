package com.roam.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.Gson
import java.time.LocalDate

// One place that keeps all app data in memory (as Compose state)
// and writes it to SharedPreferences as JSON after every change.
object RoamData {

    private lateinit var prefs: SharedPreferences
    private val gson = Gson()
    private var lastId = 0L

    val trips = mutableStateListOf<Trip>()
    val activities = mutableStateListOf<TripActivity>()
    val packing = mutableStateListOf<PackingItem>()
    val expenses = mutableStateListOf<Expense>()
    val journal = mutableStateListOf<JournalEntry>()
    val favorites = mutableStateListOf<String>()

    var userName by mutableStateOf("")
    var userBio by mutableStateOf("")
    var showCountdown by mutableStateOf(true)
    var showInspiration by mutableStateOf(true)

    fun init(context: Context) {
        if (::prefs.isInitialized) return // already loaded (e.g. after screen rotation)
        prefs = context.getSharedPreferences("roam_data", Context.MODE_PRIVATE)
        if (prefs.getBoolean("seeded", false)) {
            load()
        } else {
            resetToDemo()
        }
    }

    fun newId(): Long {
        val now = System.currentTimeMillis()
        lastId = if (now > lastId) now else lastId + 1
        return lastId
    }

    // ---------- loading & saving ----------

    private fun load() {
        trips.addAll(readList("trips", Array<Trip>::class.java))
        activities.addAll(readList("activities", Array<TripActivity>::class.java))
        packing.addAll(readList("packing", Array<PackingItem>::class.java))
        expenses.addAll(readList("expenses", Array<Expense>::class.java))
        journal.addAll(readList("journal", Array<JournalEntry>::class.java))
        favorites.addAll(prefs.getStringSet("favorites", emptySet()) ?: emptySet())
        userName = prefs.getString("userName", "Traveler") ?: "Traveler"
        userBio = prefs.getString("userBio", "") ?: ""
        showCountdown = prefs.getBoolean("showCountdown", true)
        showInspiration = prefs.getBoolean("showInspiration", true)
    }

    private fun <T> readList(key: String, type: Class<Array<T>>): List<T> {
        val json = prefs.getString(key, null) ?: return emptyList()
        return try {
            gson.fromJson(json, type).toList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save() {
        prefs.edit()
            .putBoolean("seeded", true)
            .putString("trips", gson.toJson(trips.toList()))
            .putString("activities", gson.toJson(activities.toList()))
            .putString("packing", gson.toJson(packing.toList()))
            .putString("expenses", gson.toJson(expenses.toList()))
            .putString("journal", gson.toJson(journal.toList()))
            .putStringSet("favorites", favorites.toSet())
            .putString("userName", userName)
            .putString("userBio", userBio)
            .putBoolean("showCountdown", showCountdown)
            .putBoolean("showInspiration", showInspiration)
            .apply()
    }

    private fun clearMemory() {
        trips.clear()
        activities.clear()
        packing.clear()
        expenses.clear()
        journal.clear()
        favorites.clear()
    }

    fun resetToDemo() {
        clearMemory()
        DemoData.fill(this)
        save()
    }

    fun deleteEverything() {
        clearMemory()
        save()
    }

    // ---------- trips ----------

    fun trip(id: Long): Trip? = trips.find { it.id == id }

    fun saveTrip(trip: Trip) {
        val index = trips.indexOfFirst { it.id == trip.id }
        if (index >= 0) {
            trips[index] = trip
        } else {
            trips.add(trip)
            addDefaultPacking(trip.id)
        }
        save()
    }

    fun deleteTrip(id: Long) {
        trips.removeAll { it.id == id }
        activities.removeAll { it.tripId == id }
        packing.removeAll { it.tripId == id }
        expenses.removeAll { it.tripId == id }
        // journal entries stay, they just lose the link to the trip
        for (i in journal.indices) {
            if (journal[i].tripId == id) journal[i] = journal[i].copy(tripId = null)
        }
        save()
    }

    fun upcomingTrips(): List<Trip> =
        trips.filter { !it.isPast }.sortedBy { it.startDate }

    fun pastTrips(): List<Trip> =
        trips.filter { it.isPast }.sortedByDescending { it.startDate }

    fun nextTrip(): Trip? = upcomingTrips().firstOrNull()

    // ---------- itinerary ----------

    fun activitiesFor(tripId: Long, day: Int): List<TripActivity> =
        activities.filter { it.tripId == tripId && it.day == day }.sortedBy { it.time }

    fun saveActivity(activity: TripActivity) {
        val index = activities.indexOfFirst { it.id == activity.id }
        if (index >= 0) activities[index] = activity else activities.add(activity)
        save()
    }

    fun deleteActivity(id: Long) {
        activities.removeAll { it.id == id }
        save()
    }

    // ---------- packing ----------

    fun packingFor(tripId: Long): List<PackingItem> = packing.filter { it.tripId == tripId }

    fun addPackingItem(tripId: Long, name: String, category: String) {
        packing.add(PackingItem(newId(), tripId, name, category, false))
        save()
    }

    fun togglePacked(item: PackingItem) {
        val index = packing.indexOfFirst { it.id == item.id }
        if (index >= 0) {
            packing[index] = item.copy(packed = !item.packed)
            save()
        }
    }

    fun deletePackingItem(id: Long) {
        packing.removeAll { it.id == id }
        save()
    }

    private fun addDefaultPacking(tripId: Long) {
        val defaults = listOf(
            "Passport" to "Documents",
            "ID card" to "Documents",
            "Wallet" to "Essentials",
            "Phone charger" to "Electronics",
            "Headphones" to "Electronics",
            "T-shirts" to "Clothes",
            "Hoodie" to "Clothes",
            "Pants" to "Clothes",
            "Toothbrush" to "Toiletries",
            "Sunscreen" to "Toiletries"
        )
        for ((name, category) in defaults) {
            packing.add(PackingItem(newId(), tripId, name, category, false))
        }
    }

    // ---------- expenses ----------

    fun expensesFor(tripId: Long): List<Expense> =
        expenses.filter { it.tripId == tripId }.sortedByDescending { it.date }

    fun spentFor(tripId: Long): Double = expenses.filter { it.tripId == tripId }.sumOf { it.amount }

    fun saveExpense(expense: Expense) {
        val index = expenses.indexOfFirst { it.id == expense.id }
        if (index >= 0) expenses[index] = expense else expenses.add(expense)
        save()
    }

    fun deleteExpense(id: Long) {
        expenses.removeAll { it.id == id }
        save()
    }

    // ---------- journal ----------

    fun entry(id: Long): JournalEntry? = journal.find { it.id == id }

    fun saveEntry(entry: JournalEntry) {
        val index = journal.indexOfFirst { it.id == entry.id }
        if (index >= 0) journal[index] = entry else journal.add(entry)
        save()
    }

    fun deleteEntry(id: Long) {
        journal.removeAll { it.id == id }
        save()
    }

    // ---------- favorites ----------

    fun isFavorite(destinationId: String) = favorites.contains(destinationId)

    fun toggleFavorite(destinationId: String) {
        if (favorites.contains(destinationId)) favorites.remove(destinationId)
        else favorites.add(destinationId)
        save()
    }

    // ---------- profile ----------

    fun saveProfile(name: String, bio: String) {
        userName = name
        userBio = bio
        save()
    }

    fun visitedTrips(): List<Trip> = trips.filter { !it.start.isAfter(LocalDate.now()) }
}
