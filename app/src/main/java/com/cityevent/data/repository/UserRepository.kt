package com.cityevent.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.cityevent.di.AppwriteService
import io.appwrite.ID
import io.appwrite.models.InputFile
import java.io.File
import java.io.FileOutputStream

class UserRepository {
    private val account = AppwriteService.account
    private val storage = AppwriteService.storage

    // 👇 Pastikan ini sesuai ID Bucket di Appwrite Console (misal: "posters")
    private val BucketId = "6943b99a000c16a7841a"

    // 👇 WAJIB DIISI: Copy Project ID dari Appwrite Console -> Overview
    // Contoh: "65a123bcde..."
    private val APPWRITE_PROJECT_ID = "69436cab00355b139063"

    // 1. Upload Foto & Update User Preferences
    suspend fun updateProfilePhoto(context: Context, uri: Uri): String? {
        return try {
            Log.d("USER_REPO", "Starting photo upload...")

            // A. Konversi URI (Galeri) ke File Sementara
            val inputStream = context.contentResolver.openInputStream(uri)
            val file = File(context.cacheDir, "temp_profile.jpg")
            val outputStream = FileOutputStream(file)

            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()

            // B. Upload ke Appwrite Storage
            val uploadedFile = storage.createFile(
                bucketId = BucketId,
                fileId = ID.unique(),
                file = InputFile.fromFile(file)
            )
            Log.d("USER_REPO", "File uploaded ID: ${uploadedFile.id}")

            // C. Simpan ID Foto ke Akun User
            val currentAccount = account.get()
            val newPrefs = currentAccount.prefs.data.toMutableMap()
            newPrefs["photoId"] = uploadedFile.id

            account.updatePrefs(newPrefs)
            Log.d("USER_REPO", "User prefs updated successfully")

            // D. Return URL agar UI bisa langsung menampilkan
            return getPhotoUrl(uploadedFile.id)

        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("USER_REPO", "Failed update photo: ${e.message}")
            null
        }
    }

    // 2. Helper untuk membuat URL View Gambar (VERSI FIX)
    fun getPhotoUrl(fileId: String): String {
        // 🔥 FIX UTAMA:
        // 1. Menggunakan Project ID manual (agar tidak null)
        return AppwriteService.getImageUrl(fileId)
        // 2. Menggunakan endpoint '/preview' (bukan /view) agar lebih ringan & permission lebih longgar
        // 3. Menambahkan 'width=400' agar gambar tidak terlalu besar (mencegah crash memori)

       // return "https://cloud.appwrite.io/v1/storage/buckets/$BucketId/files/$fileId/preview?project=$APPWRITE_PROJECT_ID&width=400&height=400&gravity=center&quality=90"
    }

    // 3. Update Info User Lainnya (Kota, Minat, Notif)
    suspend fun updateUserPreferences(
        city: String? = null,
        interests: List<String>? = null,
        notifications: Boolean? = null
    ): Boolean {
        return try {
            val currentAccount = account.get()
            val newPrefs = currentAccount.prefs.data.toMutableMap()

            if (city != null) newPrefs["city"] = city
            if (interests != null) newPrefs["interests"] = interests
            if (notifications != null) newPrefs["notifications"] = notifications

            account.updatePrefs(newPrefs)
            Log.d("USER_REPO", "Preferences updated successfully")
            true
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("USER_REPO", "Failed update prefs: ${e.message}")
            false
        }
    }
}