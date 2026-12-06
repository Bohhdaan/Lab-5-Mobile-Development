package com.roam.app.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Luggage
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.roam.app.components.*
import com.roam.app.data.DemoData
import com.roam.app.data.RoamData
import com.roam.app.data.expenseCategories
import com.roam.app.navigation.openTab
import com.roam.app.theme.*
import com.roam.app.utils.countdownText
import com.roam.app.utils.formatPln

// ---------------- Profile ----------------

@Composable
fun ProfileScreen(nav: NavHostController) {
    val name = RoamData.userName
    val initials = name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1).uppercase() }
    val visited = RoamData.visitedTrips()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            Modifier.padding(start = 24.dp, end = 24.dp, top = 32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(Olive),
                contentAlignment = Alignment.Center
            ) {
                Text(initials.ifBlank { "?" }, color = Paper, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 34.sp)
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Kicker("Traveler since 2024")
                Text(name, style = MaterialTheme.typography.headlineLarge)
            }
        }
        if (RoamData.userBio.isNotBlank()) {
            HandNote(
                "“${RoamData.userBio}”",
                color = Charcoal,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)
            )
        }

        // three big numbers
        Row(
            Modifier
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            BigNumber("${RoamData.trips.size}", "trips", Modifier.weight(1f))
            BigNumber("${RoamData.trips.map { it.city }.distinct().size}", "destinations", Modifier.weight(1f))
            BigNumber("${RoamData.journal.size}", "journal pages", Modifier.weight(1f))
        }

        Column(
            Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .background(PaperDark)
                .padding(20.dp)
        ) {
            Kicker("So far", color = Olive)
            Spacer(Modifier.height(6.dp))
            Text(
                "${visited.map { it.country }.distinct().size} countries, " +
                    "${visited.sumOf { it.days }} days on the road and " +
                    "${RoamData.favorites.size} places on the wish list.",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Spacer(Modifier.height(16.dp))
        MenuRow("My Trips", "upcoming and past journeys", Icons.Outlined.Luggage) { nav.openTab("trips") }
        MenuRow("Favorites", "${RoamData.favorites.size} saved destinations", Icons.Outlined.FavoriteBorder) { nav.navigate("favorites") }
        MenuRow("Travel Statistics", "days, countries, money spent", Icons.Outlined.BarChart) { nav.navigate("stats") }
        MenuRow("Settings", "profile, home screen, data", Icons.Outlined.Settings) { nav.navigate("settings") }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun BigNumber(value: String, label: String, modifier: Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.displayMedium, color = Terracotta)
        Text(label, color = Muted, fontSize = 13.sp)
    }
}

// ---------------- Favorites ----------------

@Composable
fun FavoritesScreen(nav: NavHostController) {
    val favorites = RoamData.favorites.mapNotNull { DemoData.destination(it) }

    LazyColumn(Modifier.fillMaxSize()) {
        item {
            TopBar("", onBack = { nav.popBackStack() })
            Column(Modifier.padding(horizontal = 24.dp)) {
                Kicker("Wish list")
                Text("Favorites", style = MaterialTheme.typography.displayLarge)
                HandNote("places I keep dreaming about")
                Spacer(Modifier.height(12.dp))
            }
        }
        if (favorites.isEmpty()) {
            item {
                EmptyState(
                    title = "No favorites yet",
                    text = "tap the heart on a destination",
                    buttonText = "Go to Explore",
                    onClick = { nav.openTab("explore") }
                )
            }
        }
        items(favorites, key = { it.id }) { d ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { nav.navigate("destination/${d.id}") }
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoamImage(
                    d.imageUrl, "",
                    Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(d.city, style = MaterialTheme.typography.headlineSmall)
                    Text("${d.country} · ${d.category}", color = Muted, fontSize = 13.sp)
                }
                IconButton(onClick = { RoamData.toggleFavorite(d.id) }) {
                    Icon(Icons.Filled.Favorite, contentDescription = "Remove from favorites", tint = Terracotta)
                }
            }
        }
    }
}

// ---------------- Statistics ----------------

@Composable
fun StatsScreen(nav: NavHostController) {
    val trips = RoamData.trips
    val visited = RoamData.visitedTrips()
    val countries = visited.map { it.country }.filter { it.isNotBlank() }.distinct()
    val totalDays = trips.sumOf { it.days }
    val totalSpent = RoamData.expenses.sumOf { it.amount }
    val next = RoamData.nextTrip()
    val longestTrip = trips.maxOfOrNull { it.days } ?: 1

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TopBar("", onBack = { nav.popBackStack() })
        Column(Modifier.padding(horizontal = 24.dp)) {
            Kicker("In numbers")
            Text("Travel\nstatistics", style = MaterialTheme.typography.displayLarge)
            Spacer(Modifier.height(24.dp))

            // big total trips number with smaller numbers next to it
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${trips.size}", fontFamily = Serif, fontWeight = FontWeight.Black, fontSize = 110.sp, color = Olive, lineHeight = 110.sp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.padding(bottom = 18.dp)) {
                    Text("trips in total", style = ItalicSerif)
                    Text("${trips.map { it.city }.distinct().size} destinations", fontWeight = FontWeight.Bold)
                    Text("$totalDays travel days", fontWeight = FontWeight.Bold)
                }
            }
            HorizontalDivider(color = Charcoal, thickness = 2.dp)

            Spacer(Modifier.height(20.dp))
            Kicker("Countries visited · ${countries.size}")
            Spacer(Modifier.height(8.dp))
            if (countries.isEmpty()) {
                HandNote("none yet — the first one is the best one")
            }
            for (country in countries) {
                Text(country, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(vertical = 2.dp))
            }

            Spacer(Modifier.height(24.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Terracotta)
                    .padding(20.dp)
            ) {
                Kicker("Total expenses", color = TerracottaLight)
                Text(formatPln(totalSpent), style = MaterialTheme.typography.displayMedium, color = Paper)
                Text("across all trips", color = TerracottaLight)
            }

            Spacer(Modifier.height(20.dp))
            Kicker("Where the money goes", color = Olive)
            Spacer(Modifier.height(8.dp))
            val maxCategory = expenseCategories.maxOf { c -> RoamData.expenses.filter { it.category == c }.sumOf { it.amount } }
            for (category in expenseCategories) {
                val sum = RoamData.expenses.filter { it.category == category }.sumOf { it.amount }
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(category, fontSize = 13.sp, modifier = Modifier.width(110.dp))
                    SimpleBar(if (maxCategory <= 0) 0f else (sum / maxCategory).toFloat(), Olive, Modifier.weight(1f))
                    Text(formatPln(sum), fontSize = 12.sp, modifier = Modifier.width(92.dp).padding(start = 8.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
            Kicker("Days per trip", color = Olive)
            Spacer(Modifier.height(8.dp))
            for (trip in trips.sortedBy { it.startDate }) {
                Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(trip.city, fontSize = 13.sp, modifier = Modifier.width(110.dp))
                    SimpleBar(trip.days.toFloat() / longestTrip, Terracotta, Modifier.weight(1f), height = 14)
                    Text("${trip.days} d", fontSize = 12.sp, modifier = Modifier.width(48.dp).padding(start = 8.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, Charcoal)
                    .clickable(enabled = next != null) { next?.let { nav.navigate("trip/${it.id}") } }
                    .padding(20.dp)
            ) {
                Kicker("Upcoming trip")
                if (next != null) {
                    Text(next.city, style = MaterialTheme.typography.headlineLarge)
                    HandNote(countdownText(next), color = Terracotta)
                } else {
                    HandNote("nothing planned — time to fix that")
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ---------------- Settings ----------------

@Composable
fun SettingsScreen(nav: NavHostController) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(RoamData.userName) }
    var bio by remember { mutableStateOf(RoamData.userBio) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TopBar("Settings", onBack = { nav.popBackStack() })
        Column(Modifier.padding(horizontal = 24.dp)) {
            Kicker("Profile")
            Spacer(Modifier.height(8.dp))
            FormField("Your name", name, { name = it }, if (name.isBlank()) "Name cannot be empty" else null)
            FormField("Short bio", bio, { bio = it }, null, singleLine = false)
            Button(
                onClick = {
                    RoamData.saveProfile(name.trim(), bio.trim())
                    Toast.makeText(context, "Profile saved", Toast.LENGTH_SHORT).show()
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(2.dp)
            ) { Text("Save profile") }

            Spacer(Modifier.height(32.dp))
            Kicker("Home screen")
            SettingSwitch("Show trip countdown", RoamData.showCountdown) {
                RoamData.showCountdown = it
                RoamData.save()
            }
            SettingSwitch("Show inspiration of the day", RoamData.showInspiration) {
                RoamData.showInspiration = it
                RoamData.save()
            }

            Spacer(Modifier.height(32.dp))
            Kicker("Data")
            Spacer(Modifier.height(4.dp))
            Text("Everything is saved only on this device.", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = { confirmReset = true }, shape = RoundedCornerShape(2.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Restore demo data")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { confirmClear = true }, shape = RoundedCornerShape(2.dp), modifier = Modifier.fillMaxWidth()) {
                Text("Delete all my data", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(40.dp))
            Text("Roam 1.0", fontFamily = Serif, fontWeight = FontWeight.Bold)
            HandNote("travel plans, places and memories — a student project")
            Spacer(Modifier.height(32.dp))
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = Paper,
            title = { Text("Restore demo data?") },
            text = { Text("All your current trips, expenses and journal pages will be replaced with the demo content.") },
            confirmButton = {
                TextButton(onClick = {
                    RoamData.resetToDemo()
                    name = RoamData.userName
                    bio = RoamData.userBio
                    confirmReset = false
                }) { Text("Restore") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } }
        )
    }
    if (confirmClear) {
        ConfirmDeleteDialog(
            title = "Delete all data?",
            text = "Trips, itineraries, packing lists, expenses, journal pages and favorites will be deleted. This cannot be undone.",
            onConfirm = { RoamData.deleteEverything() },
            onDismiss = { confirmClear = false }
        )
    }
}

@Composable
private fun SettingSwitch(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Olive)
        )
    }
}
