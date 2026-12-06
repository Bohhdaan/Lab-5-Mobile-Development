package com.roam.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.roam.app.components.*
import com.roam.app.data.JournalEntry
import com.roam.app.data.RoamData
import com.roam.app.theme.*
import com.roam.app.utils.formatDate
import java.time.LocalDate

@Composable
fun JournalScreen(nav: NavHostController) {
    var filterTripId by rememberSaveable { mutableLongStateOf(0L) } // 0 = all trips
    val tripsWithEntries = RoamData.trips.filter { t -> RoamData.journal.any { it.tripId == t.id } }
    val entries = RoamData.journal
        .filter { filterTripId == 0L || it.tripId == filterTripId }
        .sortedByDescending { it.date }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
            item {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp)) {
                    Kicker("${RoamData.journal.size} pages")
                    Text("Journal", style = MaterialTheme.typography.displayLarge)
                    HandNote("notes from the road")
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(selected = filterTripId == 0L, onClick = { filterTripId = 0L }, label = { Text("All") })
                    }
                    items(tripsWithEntries) { trip ->
                        FilterChip(
                            selected = filterTripId == trip.id,
                            onClick = { filterTripId = trip.id },
                            label = { Text(trip.city) }
                        )
                    }
                }
            }

            if (entries.isEmpty()) {
                item {
                    EmptyState(
                        title = "An empty notebook",
                        text = "write down the first memory",
                        buttonText = "New entry",
                        onClick = { nav.navigate("entryForm") }
                    )
                }
            }

            itemsIndexed(entries, key = { _, e -> e.id }) { index, entry ->
                val open = { nav.navigate("entry/${entry.id}") }
                // different layouts so the journal does not look like a plain list
                when {
                    entry.photoUrl.isNotBlank() && index % 2 == 0 -> PolaroidEntry(entry, tilt = if (index % 4 == 0) -2f else 2f, onClick = open)
                    entry.photoUrl.isNotBlank() -> SidePhotoEntry(entry, open)
                    else -> LinedPaperEntry(entry, open)
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { nav.navigate("entryForm") },
            icon = { Icon(Icons.Filled.Edit, contentDescription = null) },
            text = { Text("New entry") },
            containerColor = Olive,
            contentColor = Paper,
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        )
    }
}

private fun tripLabel(entry: JournalEntry): String {
    val trip = entry.tripId?.let { RoamData.trip(it) }
    return if (trip != null) "${formatDate(entry.date)} · ${trip.city}" else formatDate(entry.date)
}

@Composable
private fun PolaroidEntry(entry: JournalEntry, tilt: Float, onClick: () -> Unit) {
    Column(
        Modifier
            .padding(horizontal = 36.dp, vertical = 18.dp)
            .rotate(tilt)
            .shadow(4.dp)
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        RoamImage(entry.photoUrl, entry.title, Modifier.fillMaxWidth().height(220.dp))
        Spacer(Modifier.height(10.dp))
        Text(entry.title, style = HandStyle.copy(color = Charcoal, fontSize = 22.sp))
        Text(tripLabel(entry), color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SidePhotoEntry(entry: JournalEntry, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Kicker(tripLabel(entry), color = Olive)
            Spacer(Modifier.height(4.dp))
            Text(entry.title, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(4.dp))
            Text(entry.text, maxLines = 4, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, color = Muted)
        }
        Spacer(Modifier.width(16.dp))
        RoamImage(
            entry.photoUrl, "",
            Modifier
                .size(100.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@Composable
private fun LinedPaperEntry(entry: JournalEntry, onClick: () -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(PaperDark)
            .clickable(onClick = onClick)
    ) {
        // red margin line like in a school notebook
        Box(
            Modifier
                .padding(start = 28.dp)
                .width(1.dp)
                .fillMaxHeight()
                .background(Terracotta)
        )
        Column(Modifier.padding(16.dp)) {
            Kicker(tripLabel(entry), color = Muted)
            Spacer(Modifier.height(4.dp))
            Text(entry.title, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(
                entry.text,
                style = HandStyle.copy(color = Charcoal),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ---------------- single entry ----------------

@Composable
fun JournalEntryScreen(nav: NavHostController, entryId: Long) {
    val entry = RoamData.entry(entryId)
    var confirmDelete by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TopBar("", onBack = { nav.popBackStack() }) {
            if (entry != null) {
                IconButton(onClick = { nav.navigate("entryForm?entryId=${entry.id}") }) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit entry")
                }
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete entry")
                }
            }
        }
        if (entry == null) {
            EmptyState("Entry not found", "maybe it was deleted")
            return@Column
        }
        val trip = entry.tripId?.let { RoamData.trip(it) }

        Column(Modifier.padding(horizontal = 24.dp)) {
            Kicker(formatDate(entry.date))
            Spacer(Modifier.height(6.dp))
            Text(entry.title, style = MaterialTheme.typography.displayMedium)
            if (trip != null) {
                Spacer(Modifier.height(10.dp))
                AssistChip(
                    onClick = { nav.navigate("trip/${trip.id}") },
                    label = { Text("${trip.city} · ${trip.name}") }
                )
            }
        }
        if (entry.photoUrl.isNotBlank()) {
            Spacer(Modifier.height(16.dp))
            RoamImage(
                entry.photoUrl, entry.title,
                Modifier
                    .padding(start = 24.dp)
                    .fillMaxWidth()
                    .height(280.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            entry.text,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 28.sp),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(24.dp))
        HandNote("— ${RoamData.userName}", modifier = Modifier.padding(horizontal = 24.dp).align(Alignment.End))
        Spacer(Modifier.height(32.dp))
    }

    if (confirmDelete && entry != null) {
        ConfirmDeleteDialog(
            title = "Delete entry?",
            text = "\"${entry.title}\" will be removed from your journal.",
            onConfirm = {
                nav.popBackStack()
                RoamData.deleteEntry(entry.id)
            },
            onDismiss = { confirmDelete = false }
        )
    }
}

// ---------------- create / edit entry ----------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalFormScreen(nav: NavHostController, entryId: Long, tripId: Long) {
    val existing = RoamData.entry(entryId)
    var title by rememberSaveable { mutableStateOf(existing?.title ?: "") }
    var text by rememberSaveable { mutableStateOf(existing?.text ?: "") }
    var date by rememberSaveable { mutableStateOf(existing?.date ?: LocalDate.now().toString()) }
    var photoUrl by rememberSaveable { mutableStateOf(existing?.photoUrl ?: "") }
    var selectedTrip by rememberSaveable { mutableLongStateOf(existing?.tripId ?: tripId) } // 0 = no trip
    var tried by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TopBar(if (existing == null) "New page" else "Edit page", onBack = { nav.popBackStack() })
        Column(Modifier.padding(horizontal = 24.dp)) {
            FormField("Title", title, { title = it }, if (tried && title.isBlank()) "Title is required" else null)
            DateField("Date", date, { date = it })
            Spacer(Modifier.height(12.dp))

            Kicker("Trip", color = Olive)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = selectedTrip == 0L, onClick = { selectedTrip = 0L }, label = { Text("No trip") })
                for (trip in RoamData.trips.sortedByDescending { it.startDate }) {
                    FilterChip(
                        selected = selectedTrip == trip.id,
                        onClick = { selectedTrip = trip.id },
                        label = { Text(trip.city) }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("What happened today?") },
                minLines = 8,
                isError = tried && text.isBlank(),
                supportingText = if (tried && text.isBlank()) { { Text("Write at least a few words") } } else null,
                textStyle = HandStyle.copy(color = Charcoal),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            FormField("Photo URL (optional)", photoUrl, { photoUrl = it }, null, keyboardType = KeyboardType.Uri)
            if (photoUrl.isNotBlank()) {
                RoamImage(photoUrl, "Preview", Modifier.fillMaxWidth().height(160.dp))
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    tried = true
                    if (title.isNotBlank() && text.isNotBlank()) {
                        RoamData.saveEntry(
                            JournalEntry(
                                id = existing?.id ?: RoamData.newId(),
                                tripId = if (selectedTrip == 0L) null else selectedTrip,
                                title = title.trim(),
                                text = text.trim(),
                                date = date,
                                photoUrl = photoUrl.trim()
                            )
                        )
                        nav.popBackStack()
                    }
                },
                shape = RoundedCornerShape(2.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Olive),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (existing == null) "Save to journal" else "Save changes", fontSize = 16.sp)
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
