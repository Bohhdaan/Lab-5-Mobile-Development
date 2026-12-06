package com.roam.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roam.app.components.*
import com.roam.app.data.*
import com.roam.app.theme.*
import com.roam.app.utils.*

// ======================= ITINERARY =======================

@Composable
fun ItineraryTab(trip: Trip) {
    var selectedDay by rememberSaveable(trip.id) { mutableIntStateOf(1) }
    var editing by remember { mutableStateOf<TripActivity?>(null) }
    var adding by remember { mutableStateOf(false) }
    if (selectedDay > trip.days) selectedDay = 1

    // day selector
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    ) {
        for (day in 1..trip.days) {
            val date = trip.start.plusDays((day - 1).toLong())
            val selected = day == selectedDay
            Column(
                Modifier
                    .padding(end = 8.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (selected) Charcoal else PaperDark)
                    .clickable { selectedDay = day }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("DAY $day", style = MaterialTheme.typography.labelSmall, color = if (selected) Paper else Muted)
                Text(
                    formatShort(date),
                    fontFamily = Serif,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Paper else Charcoal
                )
            }
        }
    }

    val date = trip.start.plusDays((selectedDay - 1).toLong())
    val items = RoamData.activitiesFor(trip.id, selectedDay)

    Spacer(Modifier.height(20.dp))
    Text("Day $selectedDay", style = MaterialTheme.typography.headlineLarge)
    Text(formatDay(date), style = ItalicSerif)
    Spacer(Modifier.height(16.dp))

    if (items.isEmpty()) {
        HandNote("Nothing planned yet — leave some room for wandering.")
        Spacer(Modifier.height(8.dp))
    }

    // timeline
    items.forEachIndexed { index, activity ->
        Row(
            Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clickable { editing = activity }
        ) {
            Text(
                activity.time,
                fontFamily = Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier
                    .width(54.dp)
                    .padding(top = 2.dp)
            )
            // dot and line
            Column(
                Modifier
                    .width(20.dp)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier
                        .padding(top = 5.dp)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(if (index == 0) Terracotta else Olive)
                )
                if (index < items.size - 1) {
                    Box(
                        Modifier
                            .width(2.dp)
                            .weight(1f)
                            .background(Line)
                    )
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 10.dp, bottom = 22.dp)
            ) {
                Text(activity.title, style = MaterialTheme.typography.titleMedium)
                if (activity.location.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Place, contentDescription = null, tint = Muted, modifier = Modifier.size(14.dp))
                        Text(" ${activity.location}", color = Muted, fontSize = 13.sp)
                    }
                }
                if (activity.notes.isNotBlank()) {
                    HandNote(activity.notes, color = Olive)
                }
            }
        }
    }

    Spacer(Modifier.height(8.dp))
    OutlinedButton(onClick = { adding = true }, shape = RoundedCornerShape(2.dp)) {
        Icon(Icons.Filled.Add, contentDescription = null)
        Text(" Add activity to day $selectedDay")
    }

    if (adding) {
        ActivityDialog(
            activity = null,
            onSave = { time, title, location, notes ->
                RoamData.saveActivity(TripActivity(RoamData.newId(), trip.id, selectedDay, time, title, location, notes))
            },
            onDelete = {},
            onDismiss = { adding = false }
        )
    }
    editing?.let { activity ->
        ActivityDialog(
            activity = activity,
            onSave = { time, title, location, notes ->
                RoamData.saveActivity(activity.copy(time = time, title = title, location = location, notes = notes))
            },
            onDelete = { RoamData.deleteActivity(activity.id) },
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun ActivityDialog(
    activity: TripActivity?,
    onSave: (time: String, title: String, location: String, notes: String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(activity?.title ?: "") }
    var time by remember { mutableStateOf(activity?.time ?: "10:00") }
    var location by remember { mutableStateOf(activity?.location ?: "") }
    var notes by remember { mutableStateOf(activity?.notes ?: "") }
    var tried by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val titleError = title.isBlank()
    val timeError = !isValidTime(time)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = { Text(if (activity == null) "New activity" else "Edit activity") },
        text = {
            Column {
                OutlinedTextField(
                    value = title, onValueChange = { title = it },
                    label = { Text("Activity") }, singleLine = true,
                    isError = tried && titleError,
                    supportingText = if (tried && titleError) { { Text("Required") } } else null
                )
                OutlinedTextField(
                    value = time, onValueChange = { time = it },
                    label = { Text("Time (HH:mm)") }, singleLine = true,
                    isError = tried && timeError,
                    supportingText = if (tried && timeError) { { Text("Use format like 09:30") } } else null
                )
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                tried = true
                if (!titleError && !timeError) {
                    onSave(time, title.trim(), location.trim(), notes.trim())
                    onDismiss()
                }
            }) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (activity != null) {
                    TextButton(onClick = { confirmDelete = true }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )

    if (confirmDelete) {
        ConfirmDeleteDialog(
            title = "Delete activity?",
            text = "\"${activity?.title}\" will be removed from the plan.",
            onConfirm = { onDelete(); onDismiss() },
            onDismiss = { confirmDelete = false }
        )
    }
}

// ======================= PACKING =======================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PackingTab(trip: Trip) {
    val items = RoamData.packingFor(trip.id)
    val packed = items.count { it.packed }
    var newItem by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf(packingCategories.first()) }

    Row(verticalAlignment = Alignment.Bottom) {
        Text("$packed", style = MaterialTheme.typography.displayLarge, color = Olive)
        Text(" / ${items.size} packed", style = ItalicSerif, modifier = Modifier.padding(bottom = 8.dp))
    }
    Spacer(Modifier.height(8.dp))
    SimpleBar(if (items.isEmpty()) 0f else packed.toFloat() / items.size, Olive, height = 10)
    if (items.isNotEmpty() && packed == items.size) {
        HandNote("All packed. Bon voyage!", color = Terracotta, modifier = Modifier.padding(top = 8.dp))
    }

    // add new item
    Spacer(Modifier.height(24.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Line, RoundedCornerShape(4.dp))
            .padding(16.dp)
    ) {
        Kicker("Add something", color = Olive)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newItem,
                onValueChange = { newItem = it },
                placeholder = { Text("e.g. Umbrella") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = {
                    if (newItem.isNotBlank()) {
                        RoamData.addPackingItem(trip.id, newItem.trim(), newCategory)
                        newItem = ""
                    }
                },
                enabled = newItem.isNotBlank()
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add item")
            }
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (c in packingCategories) {
                FilterChip(
                    selected = newCategory == c,
                    onClick = { newCategory = c },
                    label = { Text(c, fontSize = 12.sp) }
                )
            }
        }
    }

    // list grouped by category
    for (category in packingCategories + items.map { it.category }.distinct().filter { it !in packingCategories }) {
        val inCategory = items.filter { it.category == category }
        if (inCategory.isEmpty()) continue
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Kicker(category, modifier = Modifier.weight(1f))
            Text("${inCategory.count { it.packed }}/${inCategory.size}", color = Muted, fontSize = 12.sp)
        }
        HorizontalDivider(color = Charcoal, modifier = Modifier.padding(top = 4.dp))
        for (item in inCategory) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { RoamData.togglePacked(item) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = item.packed,
                    onCheckedChange = { RoamData.togglePacked(item) },
                    colors = CheckboxDefaults.colors(checkedColor = Olive)
                )
                Text(
                    item.name,
                    modifier = Modifier.weight(1f),
                    color = if (item.packed) Muted else Charcoal,
                    textDecoration = if (item.packed) TextDecoration.LineThrough else null
                )
                IconButton(onClick = { RoamData.deletePackingItem(item.id) }) {
                    Icon(Icons.Outlined.Close, contentDescription = "Remove ${item.name}", tint = Muted)
                }
            }
        }
    }
    if (items.isEmpty()) {
        Spacer(Modifier.height(16.dp))
        HandNote("Your packing list is empty. Add the first thing above.")
    }
}

// ======================= BUDGET =======================

@Composable
fun BudgetTab(trip: Trip) {
    val expenses = RoamData.expensesFor(trip.id)
    val spent = expenses.sumOf { it.amount }
    val left = trip.budget - spent
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Expense?>(null) }

    Kicker("Spent so far", color = Olive)
    Text(formatPln(spent), style = MaterialTheme.typography.displayMedium)
    Text("of ${formatPln(trip.budget)} budget", style = ItalicSerif)
    Spacer(Modifier.height(12.dp))
    SimpleBar(
        if (trip.budget <= 0) 0f else (spent / trip.budget).toFloat(),
        if (left < 0) Terracotta else Olive,
        height = 12
    )
    Spacer(Modifier.height(8.dp))
    Text(
        if (left >= 0) "${formatPln(left)} left" else "${formatPln(-left)} over budget",
        fontWeight = FontWeight.Bold,
        color = if (left < 0) Terracotta else Olive
    )

    // category breakdown
    Spacer(Modifier.height(28.dp))
    Kicker("By category")
    Spacer(Modifier.height(8.dp))
    val maxCategory = expenseCategories.maxOf { c -> expenses.filter { it.category == c }.sumOf { it.amount } }
    for (category in expenseCategories) {
        val sum = expenses.filter { it.category == category }.sumOf { it.amount }
        Row(
            Modifier.padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(category, fontSize = 13.sp, modifier = Modifier.width(110.dp))
            SimpleBar(
                if (maxCategory <= 0) 0f else (sum / maxCategory).toFloat(),
                Terracotta,
                Modifier.weight(1f)
            )
            Text(
                formatPln(sum),
                fontSize = 12.sp,
                color = if (sum > 0) Charcoal else Muted,
                modifier = Modifier
                    .width(92.dp)
                    .padding(start = 8.dp)
            )
        }
    }

    Spacer(Modifier.height(28.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Kicker("Expenses (${expenses.size})", modifier = Modifier.weight(1f))
        TextButton(onClick = { adding = true }) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text(" Add expense")
        }
    }
    HorizontalDivider(color = Charcoal)
    if (expenses.isEmpty()) {
        HandNote("No expenses yet — nice and cheap so far.", modifier = Modifier.padding(top = 12.dp))
    }
    for (expense in expenses) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { editing = expense }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(TerracottaLight),
                contentAlignment = Alignment.Center
            ) {
                Text(expense.category.take(1), fontFamily = Serif, fontWeight = FontWeight.Bold, color = Terracotta)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(expense.description.ifBlank { expense.category }, style = MaterialTheme.typography.titleMedium)
                Text("${expense.category} · ${formatDate(expense.date)}", color = Muted, fontSize = 12.sp)
            }
            Text(formatPln(expense.amount), fontFamily = Serif, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(color = Line)
    }

    if (adding) {
        ExpenseDialog(trip, null, onDismiss = { adding = false })
    }
    editing?.let { ExpenseDialog(trip, it, onDismiss = { editing = null }) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpenseDialog(trip: Trip, expense: Expense?, onDismiss: () -> Unit) {
    var amount by remember { mutableStateOf(expense?.amount?.let { formatNumber(it) } ?: "") }
    var category by remember { mutableStateOf(expense?.category ?: expenseCategories.first()) }
    var description by remember { mutableStateOf(expense?.description ?: "") }
    var date by remember {
        mutableStateOf(expense?.date ?: java.time.LocalDate.now().toString())
    }
    var tried by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val value = amount.replace(",", ".").toDoubleOrNull()
    val amountError = value == null || value <= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = { Text(if (expense == null) "New expense" else "Edit expense") },
        text = {
            Column {
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("Amount (PLN)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = tried && amountError,
                    supportingText = if (tried && amountError) { { Text("Enter an amount above 0") } } else null
                )
                Spacer(Modifier.height(4.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in expenseCategories) {
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c, fontSize = 12.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text("Description") }, singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                DateField("Date", date, { date = it })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                tried = true
                if (!amountError) {
                    RoamData.saveExpense(
                        Expense(
                            id = expense?.id ?: RoamData.newId(),
                            tripId = trip.id,
                            amount = value ?: 0.0,
                            category = category,
                            description = description.trim(),
                            date = date
                        )
                    )
                    onDismiss()
                }
            }) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (expense != null) {
                    TextButton(onClick = { confirmDelete = true }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )

    if (confirmDelete && expense != null) {
        ConfirmDeleteDialog(
            title = "Delete expense?",
            text = "${formatPln(expense.amount)} — ${expense.description.ifBlank { expense.category }}",
            onConfirm = { RoamData.deleteExpense(expense.id); onDismiss() },
            onDismiss = { confirmDelete = false }
        )
    }
}
