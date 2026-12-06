package com.roam.app

import com.roam.app.data.Expense
import com.roam.app.data.RoamData
import com.roam.app.data.Trip
import com.roam.app.utils.formatPln
import com.roam.app.utils.isValidTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RoamLogicTest {

    private fun trip(start: LocalDate, days: Long) = Trip(
        id = 1, name = "Test", city = "Lisbon", country = "Portugal",
        startDate = start.toString(), endDate = start.plusDays(days - 1).toString(),
        budget = 1500.0, description = "", imageUrl = ""
    )

    @Test
    fun tripDaysAndStatus() {
        val today = LocalDate.now()
        assertEquals(5, trip(today.plusDays(10), 5).days)
        assertEquals("Upcoming", trip(today.plusDays(10), 5).status)
        assertEquals("Ongoing", trip(today.minusDays(1), 3).status)
        assertEquals("Completed", trip(today.minusDays(10), 3).status)
    }

    @Test
    fun budgetIsCalculatedFromExpenses() {
        RoamData.expenses.clear()
        RoamData.expenses.add(Expense(1, 7, 420.0, "Transport", "Flights", "2026-12-01"))
        RoamData.expenses.add(Expense(2, 7, 610.5, "Accommodation", "Hotel", "2026-12-01"))
        RoamData.expenses.add(Expense(3, 8, 99.0, "Food", "Other trip", "2026-12-01"))
        assertEquals(1030.5, RoamData.spentFor(7), 0.001)
        assertEquals(99.0, RoamData.spentFor(8), 0.001)
        assertEquals(0.0, RoamData.spentFor(9), 0.001)
    }

    @Test
    fun formatsMoneyInPln() {
        assertEquals("1 500 PLN", formatPln(1500.0))
        assertEquals("12.50 PLN", formatPln(12.5))
    }

    @Test
    fun validatesTime() {
        assertTrue(isValidTime("09:30"))
        assertTrue(isValidTime("23:59"))
        assertFalse(isValidTime("24:00"))
        assertFalse(isValidTime("9:30"))
        assertFalse(isValidTime("abc"))
    }
}
