package com.roam.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.roam.app.screens.*
import com.roam.app.theme.*

data class BottomItem(val route: String, val label: String, val icon: ImageVector)

val bottomItems = listOf(
    BottomItem("home", "Home", Icons.Outlined.Home),
    BottomItem("explore", "Explore", Icons.Outlined.Explore),
    BottomItem("trips", "My Trips", Icons.Outlined.Luggage),
    BottomItem("journal", "Journal", Icons.Outlined.AutoStories),
    BottomItem("profile", "Profile", Icons.Outlined.Person)
)

// Opens one of the 5 main sections without stacking them on top of each other
fun NavHostController.openTab(route: String) {
    navigate(route) {
        popUpTo("home") { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun RoamApp() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    Scaffold(
        containerColor = Paper,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = PaperDark, tonalElevation = 0.dp) {
                    for (item in bottomItems) {
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = { nav.openTab(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Paper,
                                selectedTextColor = Charcoal,
                                indicatorColor = Olive,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") { HomeScreen(nav) }
            composable("explore") { ExploreScreen(nav) }
            composable("trips") { TripsScreen(nav) }
            composable("journal") { JournalScreen(nav) }
            composable("profile") { ProfileScreen(nav) }

            composable("destination/{id}") { entry ->
                DestinationScreen(nav, entry.arguments?.getString("id") ?: "")
            }
            composable(
                "tripForm?tripId={tripId}&destId={destId}",
                arguments = listOf(
                    navArgument("tripId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("destId") { type = NavType.StringType; defaultValue = "" }
                )
            ) { entry ->
                TripFormScreen(
                    nav,
                    tripId = entry.arguments?.getLong("tripId") ?: 0L,
                    destinationId = entry.arguments?.getString("destId") ?: ""
                )
            }
            composable(
                "trip/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                TripDetailScreen(nav, entry.arguments?.getLong("id") ?: 0L)
            }
            composable(
                "entry/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                JournalEntryScreen(nav, entry.arguments?.getLong("id") ?: 0L)
            }
            composable(
                "entryForm?entryId={entryId}&tripId={tripId}",
                arguments = listOf(
                    navArgument("entryId") { type = NavType.LongType; defaultValue = 0L },
                    navArgument("tripId") { type = NavType.LongType; defaultValue = 0L }
                )
            ) { entry ->
                JournalFormScreen(
                    nav,
                    entryId = entry.arguments?.getLong("entryId") ?: 0L,
                    tripId = entry.arguments?.getLong("tripId") ?: 0L
                )
            }
            composable("favorites") { FavoritesScreen(nav) }
            composable("stats") { StatsScreen(nav) }
            composable("settings") { SettingsScreen(nav) }
        }
    }
}
