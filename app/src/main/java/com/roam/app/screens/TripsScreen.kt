package com.roam.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.roam.app.components.*
import com.roam.app.data.DemoData
import com.roam.app.data.RoamData
import com.roam.app.data.Trip
import com.roam.app.theme.*
import com.roam.app.utils.countdownText
import com.roam.app.utils.tripDates
import java.time.LocalDate

@Composable
fun TripsScreen(nav: NavHostController) {
    var showPast by rememberSaveable { mutableStateOf(false) }
    var tripToDelete by remember { mutableStateOf<Trip?>(null) }
    val upcoming = RoamData.upcomingTrips()
    val past = RoamData.pastTrips()
    val shown = if (showPast) past else upcoming

    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
            item {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp)) {
                    Kicker("${RoamData.trips.size} trips in the notebook")
                    Text("My Trips", style = MaterialTheme.typography.displayLarge)
                    Spacer(Modifier.height(16.dp))
                    // simple two-option switch drawn as underlined words
                    Row {
                        ToggleWord("Upcoming (${upcoming.size})", !showPast) { showPast = false }
                        Spacer(Modifier.width(24.dp))
                        ToggleWord("Past (${past.size})", showPast) { showPast = true }
                    }
                    HorizontalDivider(color = Line)
                }
            }

            if (shown.isEmpty()) {
                item {
                    EmptyState(
                        title = if (showPast) "No past trips yet" else "Nothing planned",
                        text = if (showPast) "your memories will appear here" else "every trip starts with a date",
                        buttonText = "Create a trip",
                        onClick = { nav.navigate("tripForm") }
                    )
                }
            }

            items(shown, key = { it.id }) { trip ->
                TripRow(
                    trip = trip,
                    onOpen = { nav.navigate("trip/${trip.id}") },
                    onEdit = { nav.navigate("tripForm?tripId=${trip.id}") },
                    onDelete = { tripToDelete = trip }
                )
            }
        }

        ExtendedFloatingActionButton(
            onClick = { nav.navigate("tripForm") },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("New trip") },
            containerColor = Terracotta,
            contentColor = Paper,
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        )
    }

    tripToDelete?.let { trip ->
        ConfirmDeleteDialog(
            title = "Delete trip?",
            text = "\"${trip.name}\" with its itinerary, packing list and expenses will be removed.",
            onConfirm = { RoamData.deleteTrip(trip.id) },
            onDismiss = { tripToDelete = null }
        )
    }
}

@Composable
private fun ToggleWord(text: String, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick)) {
        Text(
            text,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Charcoal else Muted,
            modifier = Modifier.padding(vertical = 8.dp)
        )
        Box(
            Modifier
                .height(3.dp)
                .width(if (selected) 40.dp else 0.dp)
                .background(Terracotta)
        )
    }
}

fun statusColor(status: String): Color = when (status) {
    "Upcoming" -> Terracotta
    "Ongoing" -> Olive
    else -> Muted
}

@Composable
private fun TripRow(trip: Trip, onOpen: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(start = 24.dp, end = 8.dp, top = 18.dp, bottom = 18.dp)
    ) {
        RoamImage(
            trip.imageUrl, trip.city,
            Modifier
                .size(width = 100.dp, height = 128.dp)
                .clip(RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Kicker(
                if (trip.status == "Upcoming") countdownText(trip) else trip.status,
                color = statusColor(trip.status)
            )
            Spacer(Modifier.height(4.dp))
            Text(trip.city, style = MaterialTheme.typography.headlineMedium)
            Text(trip.country, color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Text(tripDates(trip), style = HandStyle.copy(fontSize = 17.sp, color = Charcoal))
            Text(trip.name, fontSize = 13.sp, color = Muted, maxLines = 1)
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = "Trip options")
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(text = { Text("Open") }, onClick = { menuOpen = false; onOpen() })
                DropdownMenuItem(text = { Text("Edit") }, onClick = { menuOpen = false; onEdit() })
                DropdownMenuItem(
                    text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                    onClick = { menuOpen = false; onDelete() }
                )
            }
        }
    }
    HorizontalDivider(color = Line, modifier = Modifier.padding(horizontal = 24.dp))
}

// ---------------- Create / Edit trip ----------------

@Composable
fun TripFormScreen(nav: NavHostController, tripId: Long, destinationId: String) {
    val existing = RoamData.trip(tripId)
    val destination = DemoData.destination(destinationId)
    val defaultStart = LocalDate.now().plusDays(14)

    var name by rememberSaveable {
        mutableStateOf(existing?.name ?: destination?.let { "Weekend in ${it.city}" } ?: "")
    }
    var city by rememberSaveable { mutableStateOf(existing?.city ?: destination?.city ?: "") }
    var country by rememberSaveable { mutableStateOf(existing?.country ?: destination?.country ?: "") }
    var startDate by rememberSaveable { mutableStateOf(existing?.startDate ?: defaultStart.toString()) }
    var endDate by rememberSaveable { mutableStateOf(existing?.endDate ?: defaultStart.plusDays(3).toString()) }
    var budget by rememberSaveable { mutableStateOf(existing?.budget?.let { formatNumber(it) } ?: "") }
    var description by rememberSaveable { mutableStateOf(existing?.description ?: "") }
    var imageUrl by rememberSaveable { mutableStateOf(existing?.imageUrl ?: destination?.imageUrl ?: "") }
    var triedToSave by remember { mutableStateOf(false) }

    val budgetValue = budget.replace(",", ".").toDoubleOrNull()
    val nameError = if (name.isBlank()) "Trip name is required" else null
    val cityError = if (city.isBlank()) "Destination is required" else null
    val dateError = if (LocalDate.parse(endDate).isBefore(LocalDate.parse(startDate)))
        "End date cannot be before start date" else null
    val budgetError = if (budgetValue == null || budgetValue < 0) "Enter a valid amount, e.g. 1500" else null
    val isValid = nameError == null && cityError == null && dateError == null && budgetError == null

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TopBar(if (existing == null) "New trip" else "Edit trip", onBack = { nav.popBackStack() })
        Column(Modifier.padding(horizontal = 24.dp)) {
            HandNote(if (existing == null) "where are we going this time?" else "change of plans?")
            Spacer(Modifier.height(16.dp))

            FormField("Trip name", name, { name = it }, if (triedToSave) nameError else null)
            FormField("Destination (city)", city, { city = it }, if (triedToSave) cityError else null)
            FormField("Country", country, { country = it }, null)

            Row {
                DateField("Start", startDate, { startDate = it }, Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                DateField("End", endDate, { endDate = it }, Modifier.weight(1f), isError = dateError != null)
            }
            if (dateError != null) {
                Text(dateError, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(start = 16.dp, top = 4.dp))
            }
            Spacer(Modifier.height(8.dp))

            FormField(
                "Budget (PLN)", budget, { budget = it }, if (triedToSave) budgetError else null,
                keyboardType = KeyboardType.Decimal
            )
            FormField("Description", description, { description = it }, null, singleLine = false)
            FormField("Image URL (optional)", imageUrl, { imageUrl = it }, null, keyboardType = KeyboardType.Uri)

            if (imageUrl.isNotBlank()) {
                RoamImage(
                    imageUrl, "Preview",
                    Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    triedToSave = true
                    if (isValid) {
                        val trip = Trip(
                            id = existing?.id ?: RoamData.newId(),
                            name = name.trim(),
                            city = city.trim(),
                            country = country.trim(),
                            startDate = startDate,
                            endDate = endDate,
                            budget = budgetValue ?: 0.0,
                            description = description.trim(),
                            imageUrl = imageUrl.trim(),
                            notes = existing?.notes ?: ""
                        )
                        RoamData.saveTrip(trip)
                        if (existing == null) {
                            // go straight to the new trip, without the form in the back stack
                            nav.navigate("trip/${trip.id}") {
                                popUpTo("tripForm?tripId={tripId}&destId={destId}") { inclusive = true }
                            }
                        } else {
                            nav.popBackStack()
                        }
                    }
                },
                shape = RoundedCornerShape(2.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (existing == null) "Create trip" else "Save changes", fontSize = 16.sp)
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    error: String?,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else null,
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )
}

fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
