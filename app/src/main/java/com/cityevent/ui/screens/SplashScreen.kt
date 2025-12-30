package com.cityevent.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cityevent.R
import com.cityevent.ui.auth.AuthViewModel

@Composable
fun SplashScreen(viewModel: AuthViewModel, onNavigate: (String) -> Unit) {
    val isLoggedIn = viewModel.isLoggedIn.collectAsState().value

    // 1. Logika Pengecekan Sesi
    LaunchedEffect(Unit) {
        viewModel.checkUserSession()
    }

    // 2. Logika Navigasi
    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn == true) {
            onNavigate("home")
        } else if (isLoggedIn == false) {
            onNavigate("onboarding")
        }
    }

    // 3. Tampilan UI dengan Logo
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // --- BAGIAN LOGO (DIPERBAIKI) ---
            Image(
                // Pastikan kamu sudah rename file 'app_logo.png' menjadi 'app_logo.png' di folder drawable
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Logo Aplikasi",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            // --------------------------------

            Text(
                text = "CityEvent",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = com.cityevent.ui.screens.TextBlack
            )

            Text(
                text = "DISCOVER YOUR CITY",
                fontSize = 14.sp,
                color = com.cityevent.ui.screens.TextGrey
            )
        }
    }
}