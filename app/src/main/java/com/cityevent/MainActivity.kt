package com.cityevent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cityevent.di.AppwriteService
import com.cityevent.navigation.CityEventNavigation
import com.cityevent.ui.auth.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi Appwrite
        AppwriteService.init(applicationContext)

        setContent {
            // Inisialisasi ViewModel
            val authViewModel: AuthViewModel = viewModel()

            // Panggil Navigasi Utama
            CityEventNavigation(authViewModel = authViewModel)
        }
    }
}