package com.roam.app.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.roam.app.components.*
import com.roam.app.data.RoamData
import com.roam.app.data.Trip
import com.roam.app.theme.*
import com.roam.app.utils.countdownText
import com.roam.app.utils.formatDate
import com.roam.app.utils.formatPln
import com.roam.app.utils.tripDates

private val tabs = listOf("Overview", "Itinerary", "Packing", "Budget", "Notes")

@Composable
fun TripDetailScreen(nav: NavHostController, tripId: Long) {
    val trip = RoamData.trip(tripId)
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var confirmDelete by remember { mutableStateOf(false) }

    if (trip == null) {
        Column {
            TopBar("Trip", onBack = { nav.popBackStack() })
            EmptyState("This trip no longer exists", "maybe it was deleted")
        }
        return
    }

    val spent = RoamData.spentFor(trip.id)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ---- header photo with buttons ----
        Box {
            RoamImage(trip.imageUrl, trip.city, Modifier.fillMaxWidth().height(260.dp))
            Row(Modifier.fillMaxWidth().padding(16.dp)) {
                PhotoButton(Icons.AutoMirrored.Filled.ArrowBack, "Back") { nav.popBackStack() }
                Spacer(Modifier.weight(1f))
                PhotoButton(Icons.Outlined.Edit, "Edit trip") { nav.navigate("tripForm?tripId=${trip.id}") }
                Spacer(Modifier.width(8.dp))
                PhotoButton(Icons.Outlined.DeleteOutline, "Delete trip") { confirmDelete = true }
            }
        }

        Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Kicker(trip.status, color = statusColor(trip.status))
                if (trip.status == "Upcoming") {
                    Text("  ·  ", color = Muted)
                    HandNote(countdownText(trip), color = Terracotta)
                }
            }
            Text(trip.city, style = MaterialTheme.typography.displayLarge)
            Text("${trip.country} · ${tripDates(trip)}", style = ItalicSerif)
            Spacer(Modifier.height(4.dp))
            Text(trip.name, color = Muted)
        }

        // ---- numbers strip ----
        Row(
            Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .border(1.dp, Charcoal)
        ) {
            NumberCell("${trip.days}", "days", Modifier.weight(0.7f))
            VerticalLine()
            NumberCell(formatPln(trip.budget).removeSuffix(" PLN"), "budget", Modifier.weight(1f))
            VerticalLine()
            NumberCell(formatPln(spent).removeSuffix(" PLN"), "spent", Modifier.weight(1f))
            VerticalLine()
            val left = trip.budget - spent
            NumberCell(
                formatPln(left).removeSuffix(" PLN"),
                "left",
                Modifier.weight(1f),
                color = if (left < 0) Terracotta else Olive
            )
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Paper,
            contentColor = Charcoal,
            edgePadding = 16.dp,
            indicator = { positions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(positions[selectedTab]),
                    color = Terracotta
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }
        HorizontalDivider(color = Line)

        Column(Modifier.padding(24.dp)) {
            when (selectedTab) {
                0 -> OverviewTab(trip, nav, onOpenTab = { selectedTab = it })
                1 -> ItineraryTab(trip)
                2 -> PackingTab(trip)
                3 -> BudgetTab(trip)
                4 -> NotesTab(trip)
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (confirmDelete) {
        ConfirmDeleteDialog(
            title = "Delete trip?",
            text = "\"${trip.name}\" with its itinerary, packing list and expenses will be removed.",
            onConfirm = {
                nav.popBackStack()
                RoamData.deleteTrip(trip.id)
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

@Composable
private fun NumberCell(value: String, label: String, modifier: Modifier, color: androidx.compose.ui.graphics.Color = Charcoal) {
    Column(modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color, maxLines = 1)
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = Muted)
    }
}

@Composable
private fun VerticalLine() {
    Box(
        Modifier
            .width(1.dp)
            .height(56.dp)
            .background(Charcoal)
    )
}

@Composable
private fun OverviewTab(trip: Trip, nav: NavHostController, onOpenTab: (Int) -> Unit) {
    val packing = RoamData.packingFor(trip.id)
    val packed = packing.count { it.packed }
    val spent = RoamData.spentFor(trip.id)
    val plannedCount = RoamData.activities.count { it.tripId == trip.id }
    val firstActivity = RoamData.activitiesFor(trip.id, 1).firstOrNull()
    val entries = RoamData.journal.filter { it.tripId == trip.id }.sortedByDescending { it.date }

    if (trip.description.isNotBlank()) {
        Text(trip.description, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(24.dp))
    }

    Kicker("At a glance", color = Olive)
    Spacer(Modifier.height(12.dp))

    GlanceRow("Packing", "$packed of ${packing.size} packed", onClick = { onOpenTab(2) }) {
        SimpleBar(if (packing.isEmpty()) 0f else packed.toFloat() / packing.size, Olive)
    }
    GlanceRow("Budget", "${formatPln(spent)} of ${formatPln(trip.budget)}", onClick = { onOpenTab(3) }) {
        SimpleBar(
            if (trip.budget <= 0) 0f else (spent / trip.budget).toFloat(),
            if (spent > trip.budget) Terracotta else Olive
        )
    }
    GlanceRow("Itinerary", "$plannedCount activities planned", onClick = { onOpenTab(1) }) {
        if (firstActivity != null) {
            HandNote("first: ${firstActivity.time} — ${firstActivity.title}", color = Charcoal)
        } else {
            HandNote("nothing planned yet")
        }
    }

    Spacer(Modifier.height(28.dp))
    Row(verticalAlignment = Alignment.Bottom) {
        SectionTitle("Journal", "Pages from this trip", Modifier.weight(1f))
    }
    Spacer(Modifier.height(8.dp))
    if (entries.isEmpty()) {
        HandNote("no pages yet")
    }
    for (entry in entries) {
        Column(
            Modifier
                .fillMaxWidth()
                .clickable { nav.navigate("entry/${entry.id}") }
                .padding(vertical = 10.dp)
        ) {
            Kicker(formatDate(entry.date), color = Muted)
            Text(entry.title, style = MaterialTheme.typography.titleLarge)
            Text(entry.text, maxLines = 2, overflow = TextOverflow.Ellipsis, color = Muted, fontSize = 14.sp)
        }
        HorizontalDivider(color = Line)
    }
    Spacer(Modifier.height(12.dp))
    OutlinedButton(
        onClick = { nav.navigate("entryForm?tripId=${trip.id}") },
        shape = RoundedCornerShape(2.dp)
    ) {
        Text("Write about this trip")
    }
}

@Composable
private fun GlanceRow(title: String, value: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
    ) {
        Row {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(value, color = Muted, fontSize = 14.sp)
        }
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun NotesTab(trip: Trip) {
    val context = LocalContext.current
    var notes by rememberSaveable(trip.id) { mutableStateOf(trip.notes) }

    Kicker("Notes", color = Olive)
    HandNote("addresses, reminders, things to try…")
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        minLines = 8,
        placeholder = { Text("Write anything here") },
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = PaperDark,
            focusedContainerColor = PaperDark
        )
    )
    Spacer(Modifier.height(12.dp))
    Button(
        onClick = {
            RoamData.saveTrip(trip.copy(notes = notes))
            Toast.makeText(context, "Notes saved", Toast.LENGTH_SHORT).show()
        },
        enabled = notes != trip.notes,
        shape = RoundedCornerShape(2.dp)
    ) {
        Text("Save notes")
    }
}
