package com.roam.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.roam.app.components.*
import com.roam.app.data.DemoData
import com.roam.app.data.Destination
import com.roam.app.data.RoamData
import com.roam.app.data.exploreCategories
import com.roam.app.theme.*

@Composable
fun ExploreScreen(nav: NavHostController) {
    var search by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }

    val filtered = DemoData.destinations.filter { d ->
        val matchesSearch = search.isBlank() ||
            d.city.contains(search, ignoreCase = true) ||
            d.country.contains(search, ignoreCase = true)
        val matchesCategory = when (category) {
            "All" -> true
            "Saved" -> RoamData.isFavorite(d.id)
            else -> d.category == category
        }
        matchesSearch && matchesCategory
    }

    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp)) {
                Kicker("Explore")
                Text("Where to\nnext?", style = MaterialTheme.typography.displayLarge)
                HandNote("ten cities we keep coming back to")
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search a city or country") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listOf("All") + exploreCategories + "Saved") { c ->
                    FilterChip(
                        selected = category == c,
                        onClick = { category = c },
                        label = { Text(if (c == "Saved") "♥ Saved" else c) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Charcoal,
                            selectedLabelColor = Paper
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    title = "Nothing found",
                    text = if (category == "Saved") "no saved places yet" else "try another name or category",
                    buttonText = "Clear filters",
                    onClick = { search = ""; category = "All" }
                )
            }
        }

        itemsIndexed(filtered) { index, destination ->
            val open = { nav.navigate("destination/${destination.id}") }
            if (index == 0) {
                FeaturedDestination(destination, open)
            } else {
                DestinationRow(destination, imageOnLeft = index % 2 == 1, onClick = open)
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun FavoriteButton(destinationId: String) {
    val fav = RoamData.isFavorite(destinationId)
    IconButton(onClick = { RoamData.toggleFavorite(destinationId) }) {
        Icon(
            if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (fav) "Remove from favorites" else "Add to favorites",
            tint = if (fav) Terracotta else Charcoal
        )
    }
}

@Composable
private fun FeaturedDestination(d: Destination, onClick: () -> Unit) {
    Column(
        Modifier
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable(onClick = onClick)
    ) {
        RoamImage(
            d.imageUrl, d.city,
            Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(4.dp))
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Kicker("${d.category} · ${d.mood}", modifier = Modifier.weight(1f))
            FavoriteButton(d.id)
        }
        Text(d.city, style = MaterialTheme.typography.displayMedium)
        Text(d.country, style = ItalicSerif)
        Spacer(Modifier.height(6.dp))
        Text(d.shortText, color = Charcoal)
        HorizontalDivider(color = Line, modifier = Modifier.padding(top = 20.dp))
    }
}

@Composable
private fun DestinationRow(d: Destination, imageOnLeft: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        val image = @Composable {
            RoamImage(
                d.imageUrl, d.city,
                Modifier
                    .size(width = 120.dp, height = 150.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
        }
        if (imageOnLeft) {
            image()
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Kicker(d.category, color = Olive, modifier = Modifier.weight(1f))
                FavoriteButton(d.id)
            }
            Text(d.city, style = MaterialTheme.typography.headlineMedium)
            Text(d.country, color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            Text(d.shortText, maxLines = 3, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
        }
        if (!imageOnLeft) {
            Spacer(Modifier.width(16.dp))
            image()
        }
    }
}

@Composable
fun DestinationScreen(nav: NavHostController, id: String) {
    val d = DemoData.destination(id)
    if (d == null) {
        TopBar("Not found", onBack = { nav.popBackStack() })
        return
    }
    val fav = RoamData.isFavorite(d.id)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box {
            RoamImage(d.imageUrl, d.city, Modifier.fillMaxWidth().height(380.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                PhotoButton(Icons.AutoMirrored.Filled.ArrowBack, "Back") { nav.popBackStack() }
                Spacer(Modifier.weight(1f))
                PhotoButton(
                    if (fav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    "Favorite",
                    tint = if (fav) Terracotta else Charcoal
                ) { RoamData.toggleFavorite(d.id) }
            }
        }

        // title block overlapping the photo a little, like a magazine page
        Column(
            Modifier
                .offset(y = (-36).dp)
                .padding(end = 48.dp)
                .background(Paper)
                .padding(start = 24.dp, top = 20.dp, end = 16.dp)
        ) {
            Kicker("${d.category} · ${d.mood}")
            Text(d.city, style = MaterialTheme.typography.displayLarge)
            Text(d.country, style = ItalicSerif)
        }

        Column(Modifier.padding(horizontal = 24.dp).offset(y = (-16).dp)) {
            // first letter bigger, like a drop cap
            Row {
                Text(
                    d.description.take(1),
                    fontFamily = Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 52.sp,
                    color = Olive,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(d.description.drop(1), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
            }

            Spacer(Modifier.height(24.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, Line)
                    .padding(vertical = 14.dp)
            ) {
                InfoCell("Best time", d.bestTime, Modifier.weight(1f))
                InfoCell("Language", d.language, Modifier.weight(1f))
                InfoCell("Currency", d.currency, Modifier.weight(1f))
            }

            Spacer(Modifier.height(28.dp))
            SectionTitle("Suggested", "Places worth the walk")
            Spacer(Modifier.height(8.dp))
            d.places.forEachIndexed { i, place ->
                Row(Modifier.padding(vertical = 8.dp)) {
                    Text(
                        "%02d".format(i + 1),
                        fontFamily = Serif,
                        fontWeight = FontWeight.Bold,
                        color = Terracotta,
                        fontSize = 20.sp,
                        modifier = Modifier.width(40.dp)
                    )
                    Text(place, modifier = Modifier.padding(top = 2.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .background(PaperDark)
            ) {
                Box(
                    Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(Terracotta)
                )
                Column(Modifier.padding(20.dp)) {
                    Kicker("Travel notes", color = Olive)
                    Spacer(Modifier.height(6.dp))
                    Text(d.notes, style = HandStyle.copy(color = Charcoal))
                }
            }

            Spacer(Modifier.height(28.dp))
            Button(
                onClick = { nav.navigate("tripForm?destId=${d.id}") },
                shape = RoundedCornerShape(2.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Plan a trip to ${d.city}", fontSize = 16.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun InfoCell(label: String, value: String, modifier: Modifier) {
    Column(modifier.padding(horizontal = 8.dp)) {
        Kicker(label, color = Muted)
        Spacer(Modifier.height(4.dp))
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}
