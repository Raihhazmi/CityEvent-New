package com.cityevent.ui.screens

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// --- SHARED COLORS ---
val BrandPrimary = Color(0xFF6200EE)
val TextBlack = Color(0xFF1D1617)
val TextGrey = Color(0xFF7B6F72)
val BgColor = Color(0xFFF9F9F9)
val CardWhite = Color.White

// --- SHARED BOTTOM NAV BAR ---
@Composable
fun BottomNavBar(onNavigate: (String) -> Unit, currentRoute: String) {
    NavigationBar(containerColor = CardWhite, tonalElevation = 8.dp) {
        // 1. HOME
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") },
            selected = currentRoute == "home",
            onClick = { if(currentRoute != "home") onNavigate("home") },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = BrandPrimary)
        )
        // 2. EVENTS
        NavigationBarItem(
            icon = { Icon(Icons.Default.CalendarMonth, null) },
            label = { Text("Events") },
            selected = currentRoute == "events",
            onClick = { if(currentRoute != "events") onNavigate("events") }
        )
        // 3. ADD / SUBMIT
        NavigationBarItem(
            icon = { Icon(Icons.Default.AddCircle, null, modifier = Modifier.size(32.dp)) },
            label = { Text("") },
            selected = false,
            onClick = { onNavigate("submit") },
            colors = NavigationBarItemDefaults.colors(unselectedIconColor = BrandPrimary)
        )
        // 4. SAVED
        NavigationBarItem(
            icon = { Icon(Icons.Default.FavoriteBorder, null) },
            label = { Text("Saved") },
            selected = currentRoute == "saved",
            onClick = { if(currentRoute != "saved") onNavigate("saved") }
        )
        // 5. PROFILE (MASALAHNYA ADA DISINI SEBELUMNYA)
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profile") },
            selected = currentRoute == "profile",
            // 👇 SEBELUMNYA INI KOSONG { }, SEKARANG HARUS DIISI:
            onClick = { if(currentRoute != "profile") onNavigate("profile") }
        )
    }
}