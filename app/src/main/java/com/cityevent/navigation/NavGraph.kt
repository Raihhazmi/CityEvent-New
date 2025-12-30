package com.cityevent.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cityevent.ui.auth.AuthViewModel
import com.cityevent.ui.screens.HomeScreen
import com.cityevent.ui.screens.LoginScreen
import com.cityevent.ui.screens.OnboardingScreen
import com.cityevent.ui.screens.SplashScreen
import com.cityevent.ui.screens.SubmitEventScreen
import com.cityevent.ui.screens.EventsScreen
import com.cityevent.ui.screens.EventDetailScreen
import com.cityevent.ui.screens.SavedScreen
import com.cityevent.ui.screens.ProfileScreen

@Composable
fun CityEventNavigation(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        // 1. SPLASH SCREEN
        composable("splash") {
            SplashScreen(
                viewModel = authViewModel,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }

        // 2. ONBOARDING SCREEN
        composable("onboarding") {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate("login")
                }
            )
        }

        // 3. LOGIN SCREEN
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // 4. HOME SCREEN
        composable("home") {
            HomeScreen(
                onNavigateToDetail = { route ->
                    when(route) {
                        "submit" -> navController.navigate("submit")
                        "events" -> navController.navigate("events")
                        "saved" -> navController.navigate("saved")
                        "profile" -> navController.navigate("profile") // ✅ Menu Profile
                        "home" -> { /* Diam di tempat */ }
                        else -> navController.navigate("detail/$route") // ID Event
                    }
                }
            )
        }

        // 5. SUBMIT EVENT SCREEN
        composable("submit") {
            SubmitEventScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 6. EVENTS SCREEN
        composable("events") {
            EventsScreen(
                onNavigateToDetail = { route ->
                    when (route) {
                        "submit" -> navController.navigate("submit")
                        "home" -> navController.navigate("home") { popUpTo("home") { inclusive = false } }
                        "saved" -> navController.navigate("saved")
                        "profile" -> navController.navigate("profile") // ✅ Ditambahkan
                        "events" -> { /* Diam di tempat */ }
                        else -> navController.navigate("detail/$route")
                    }
                }
            )
        }

        // 7. EVENT DETAIL SCREEN
        composable("detail/{eventId}") { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId")
            if (eventId != null) {
                EventDetailScreen(
                    eventId = eventId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        // 8. SAVED SCREEN
        composable("saved") {
            SavedScreen(
                onNavigateToDetail = { routeOrId ->
                    when (routeOrId) {
                        "home" -> navController.navigate("home") { popUpTo("home") { inclusive = false } }
                        "events" -> navController.navigate("events")
                        "submit" -> navController.navigate("submit")
                        "profile" -> navController.navigate("profile") // ✅ Ditambahkan
                        "saved" -> { /* Diam di tempat */ }
                        else -> navController.navigate("detail/$routeOrId")
                    }
                }
            )
        }

        // 9. PROFILE SCREEN (LOGIC LOGOUT SUDAH DIPERBAIKI)
        composable("profile") {
            ProfileScreen(
                onNavigate = { route ->
                    when (route) {
                        "login" -> { // Saat tombol Logout ditekan

                            // 🔥 FIX UTAMA: Reset state AuthViewModel secara paksa
                            // Ini kuncinya! Agar LoginScreen tidak menganggap user masih login
                            authViewModel.resetSession()

                            // Navigasi ke Login dan hapus SEMUA history tumpukan (Backstack)
                            // popUpTo(0) artinya hapus semua layar sebelumnya sampai habis
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                        "home" -> navController.navigate("home") { popUpTo("home") { inclusive = false } }
                        "events" -> navController.navigate("events")
                        "saved" -> navController.navigate("saved")
                        "submit" -> navController.navigate("submit")
                        "profile" -> { /* Diam di tempat */ }
                    }
                }
            )
        }
    }
}