package com.roam.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.roam.app.components.*
import com.roam.app.data.DemoData
import com.roam.app.data.RoamData
import com.roam.app.data.Trip
import com.roam.app.theme.*
import com.roam.app.utils.daysUntil
import com.roam.app.utils.formatDate
import com.roam.app.utils.tripDates
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(nav: NavHostController) {
    val nextTrip = RoamData.nextTrip()
    val saved = RoamData.favorites.mapNotNull { DemoData.destination(it) }.reversed()
    val lastEntry = RoamData.journal.maxByOrNull { it.date }
    // a different destination every day
    val inspiration = DemoData.destinations[LocalDate.now().dayOfYear % DemoData.destinations.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ---- masthead ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 20.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                "Roam",
                fontFamily = Serif,
                fontWeight = FontWeight.Black,
                fontSize = 30.sp,
                letterSpacing = (-1).sp,
                modifier = Modifier.weight(1f)
            )
            Kicker(
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)),
                color = Muted
            )
        }
        HorizontalDivider(color = Charcoal, thickness = 2.dp, modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp))

        Text(
            "${greeting()},\n${RoamData.userName}.",
            style = MaterialTheme.typography.displayLarge,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp)
        )
        Text(
            "Your next adventure starts here",
            style = ItalicSerif,
            modifier = Modifier.padding(start = 24.dp, top = 4.dp)
        )

        Spacer(Modifier.height(28.dp))

        // ---- upcoming trip ----
        if (nextTrip != null) {
            UpcomingTrip(nextTrip, onOpen = { nav.navigate("trip/${nextTrip.id}") })
        } else {
            EmptyState(
                title = "No trips on the horizon",
                text = "the map is waiting for you…",
                buttonText = "Plan a trip",
                onClick = { nav.navigate("tripForm") }
            )
        }

        // ---- quick action ----
        Row(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .fillMaxWidth()
                .border(1.dp, Charcoal, RoundedCornerShape(2.dp))
                .clickable { nav.navigate("tripForm") }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = Terracotta)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Plan a new trip", style = MaterialTheme.typography.titleMedium)
                Text("dates, budget, packing — all in one place", color = Muted, fontSize = 13.sp)
            }
            Text("→", fontSize = 22.sp)
        }

        // ---- recently saved places ----
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 12.dp, top = 12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            SectionTitle("Saved places", "Recently saved", Modifier.weight(1f))
            TextButton(onClick = { nav.navigate("favorites") }) { Text("See all") }
        }
        Spacer(Modifier.height(12.dp))
        if (saved.isEmpty()) {
            HandNote(
                "Tap the heart on any destination in Explore to keep it here.",
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(saved.take(6)) { place ->
                    Column(
                        Modifier
                            .width(130.dp)
                            .clickable { nav.navigate("destination/${place.id}") }
                    ) {
                        RoamImage(
                            place.imageUrl,
                            place.city,
                            Modifier
                                .size(130.dp, 170.dp)
                                .clip(RoundedCornerShape(topStart = 65.dp, topEnd = 65.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(place.city, style = MaterialTheme.typography.titleLarge)
                        Text(place.country, color = Muted, fontSize = 13.sp)
                    }
                }
            }
        }

        // ---- inspiration ----
        if (RoamData.showInspiration) {
            Spacer(Modifier.height(32.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Olive)
                    .clickable { nav.navigate("destination/${inspiration.id}") }
                    .padding(24.dp)
            ) {
                Kicker("Inspiration of the day", color = OliveLight)
                Spacer(Modifier.height(10.dp))
                Text(
                    "“${inspiration.shortText}”",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Paper
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "— ${inspiration.city}, ${inspiration.country}",
                        style = HandStyle.copy(color = OliveLight),
                        modifier = Modifier.weight(1f)
                    )
                    Text("Read →", color = Paper, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ---- from the journal ----
        if (lastEntry != null) {
            Column(
                Modifier
                    .padding(24.dp)
                    .clickable { nav.navigate("entry/${lastEntry.id}") }
            ) {
                Kicker("From your journal · ${formatDate(lastEntry.date)}", color = Olive)
                Spacer(Modifier.height(6.dp))
                Text(lastEntry.title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    lastEntry.text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Muted
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun UpcomingTrip(trip: Trip, onOpen: () -> Unit) {
    Column(Modifier.padding(horizontal = 24.dp)) {
        Kicker("Next up")
        Spacer(Modifier.height(8.dp))
        Box {
            RoamImage(
                trip.imageUrl,
                trip.city,
                Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(end = 28.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .clickable(onClick = onOpen)
            )
            // countdown "stamp" overlapping the photo
            if (RoamData.showCountdown) {
                val days = daysUntil(trip.start)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(y = 24.dp)
                        .rotate(-8f)
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Terracotta)
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (days > 0) {
                        Text("$days", color = Paper, fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 32.sp)
                        Text(if (days == 1L) "DAY LEFT" else "DAYS LEFT", color = Paper, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text("ON THE ROAD", color = Paper, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(trip.city, style = MaterialTheme.typography.displayMedium)
        Text("${trip.country} · ${tripDates(trip)}", style = ItalicSerif)
        Spacer(Modifier.height(6.dp))
        Text(trip.name, color = Muted)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onOpen, shape = RoundedCornerShape(2.dp)) {
            Text("Open trip details")
        }
    }
}

private fun greeting(): String {
    val hour = LocalTime.now().hour
    return when (hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
}
