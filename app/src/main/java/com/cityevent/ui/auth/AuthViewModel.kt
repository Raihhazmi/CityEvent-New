package com.cityevent.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cityevent.data.repository.AuthRepository
import io.appwrite.exceptions.AppwriteException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository = AuthRepository()) : ViewModel() {
    // State untuk status login: null (loading), true (sudah login), false (belum login)
    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    // State untuk menampung pesan error (misal: "Password salah")
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    // State loading saat tombol ditekan
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    // 🔥 FUNGSI BARU: Paksa reset status login di UI
    fun resetSession() {
        // Kita ubah jadi false DULUAN agar UI Login Screen tidak mengira user masih login
        _isLoggedIn.value = false

        // Cek ke server untuk memastikan (opsional, tapi bagus untuk sinkronisasi)
        checkUserSession()
    }

    fun checkUserSession() {
        viewModelScope.launch {
            _isLoggedIn.value = repository.checkSession()
        }
    }

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.login(email, pass)
                _isLoggedIn.value = true
            } catch (e: AppwriteException) {
                _errorMessage.value = "Login Gagal: ${e.message}"
            } catch (e: Exception) {
                _errorMessage.value = "Terjadi kesalahan koneksi"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(email: String, pass: String, name: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                // 1. Buat akun
                repository.register(email, pass, name)
                // 2. Langsung login otomatis setelah register sukses
                repository.login(email, pass)
                _isLoggedIn.value = true
            } catch (e: AppwriteException) {
                _errorMessage.value = "Register Gagal: ${e.message}"
            } catch (e: Exception) {
                _errorMessage.value = "Terjadi kesalahan koneksi"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                repository.logout()
            } catch (e: Exception) {
                // Abaikan error saat logout (misal token expired)
            }
            _isLoggedIn.value = false
        }
    }
}