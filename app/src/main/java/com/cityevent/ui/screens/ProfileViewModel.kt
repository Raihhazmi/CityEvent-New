package com.cityevent.ui.screens

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cityevent.data.repository.AuthRepository
import com.cityevent.data.repository.UserRepository
import com.cityevent.di.AppwriteService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserProfileState(
    val name: String = "Loading...",
    val email: String = "Loading...",
    val photoUrl: String = "",
    val city: String = "Pilih Kota",
    val interests: List<String> = listOf("Music", "Tech"),
    val isNotificationEnabled: Boolean = true
)

class ProfileViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserProfileState())
    val uiState = _uiState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        fetchUserProfile()
    }

    fun fetchUserProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Cek Session
                val account = AppwriteService.account.get()
                val prefs = account.prefs.data

                // Ambil Photo URL
                val photoId = prefs["photoId"] as? String
                val finalPhotoUrl = if (!photoId.isNullOrEmpty()) {
                    userRepository.getPhotoUrl(photoId)
                } else {
                    "https://ui-avatars.com/api/?name=${account.name}&background=random&size=200&bold=true"
                }

                // Ambil data lain (City & Interests)
                val savedCity = prefs["city"] as? String ?: "Pilih Kota"

                // Konversi aman List dari JSON/Map
                val rawInterests = prefs["interests"]
                val savedInterests = if (rawInterests is List<*>) {
                    rawInterests.map { it.toString() }
                } else {
                    listOf("Music", "Tech")
                }

                val savedNotif = (prefs["notifications"] as? Boolean) ?: true

                _uiState.value = _uiState.value.copy(
                    name = account.name,
                    email = account.email,
                    photoUrl = finalPhotoUrl,
                    city = savedCity,
                    interests = savedInterests,
                    isNotificationEnabled = savedNotif
                )

            } catch (e: Exception) {
                Log.e("PROFILE_VM", "Session Error: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateProfilePhoto(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val newUrl = userRepository.updateProfilePhoto(context, uri)
                if (newUrl != null) {
                    // Tambah timestamp agar UI refresh gambar
                    _uiState.value = _uiState.value.copy(photoUrl = "$newUrl&t=${System.currentTimeMillis()}")
                }
            } catch (e: Exception) {
                Log.e("PROFILE_VM", "Upload Error: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ✅ FUNGSI YANG HILANG (UPDATE CITY)
    fun updateCity(newCity: String) {
        // Update UI langsung
        _uiState.value = _uiState.value.copy(city = newCity)
        // Simpan ke Server
        viewModelScope.launch {
            userRepository.updateUserPreferences(city = newCity)
        }
    }

    // ✅ FUNGSI YANG HILANG (UPDATE INTERESTS)
    fun updateInterests(newInterests: List<String>) {
        // Update UI langsung
        _uiState.value = _uiState.value.copy(interests = newInterests)
        // Simpan ke Server
        viewModelScope.launch {
            userRepository.updateUserPreferences(interests = newInterests)
        }
    }

    fun toggleNotification(isEnabled: Boolean) {
        _uiState.value = _uiState.value.copy(isNotificationEnabled = isEnabled)
        viewModelScope.launch {
            userRepository.updateUserPreferences(notifications = isEnabled)
        }
    }

    // 🔥 FUNGSI LOGOUT YANG DIPERBAIKI 🔥
    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                // Coba logout dari server Appwrite
                authRepository.logout()
                Log.d("PROFILE_VM", "Logout Success from Server")
            } catch (e: Exception) {
                // Jika error (misal session sudah habis/guest), tetap lanjut logout di lokal
                Log.e("PROFILE_VM", "Logout Error (ignored): ${e.message}")
            } finally {
                // 1. Reset State UI agar data hilang dari memori
                _uiState.value = UserProfileState() // Kembali ke default

                // 2. Panggil navigasi ke Login Screen (Wajib jalan apapun yang terjadi)
                onSuccess()
            }
        }
    }
}