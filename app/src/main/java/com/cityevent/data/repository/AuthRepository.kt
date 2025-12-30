package com.cityevent.data.repository

import com.cityevent.di.AppwriteService
import io.appwrite.models.Session

class AuthRepository {
    // Variabel ini private, tidak bisa diakses langsung dari luar
    private val account = AppwriteService.account

    // Fungsi untuk Register (ID Otomatis menggunakan 'unique()')
    suspend fun register(email: String, pass: String, name: String) {
        account.create(userId = "unique()", email = email, password = pass, name = name)
    }

    // Fungsi untuk Login
    suspend fun login(email: String, pass: String): Session {
        return account.createEmailPasswordSession(email, pass)
    }

    // Cek Session untuk Splash Screen
    suspend fun checkSession(): Boolean {
        return try {
            account.get()
            true
        } catch (e: Exception) {
            false
        }
    }

    // Fungsi Logout
    suspend fun logout() {
        account.deleteSession("current")
    }
    suspend fun getUserId(): String {
        return try {
            val user = account.get()
            user.id
        } catch (e: Exception) {
            throw Exception("User not logged in")
        }
    }

    // --- FUNGSI BARU (JEMBATAN AKSES DATA USER) ---
    suspend fun getUserName(): String {
        return try {
            val user = account.get()
            user.name
        } catch (e: Exception) {
            "User CityEvent" // Default jika gagal ambil nama
        }
    }

}