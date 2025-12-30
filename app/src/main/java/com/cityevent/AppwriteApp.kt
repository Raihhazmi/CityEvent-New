package com.cityevent

import android.app.Application
import io.appwrite.Client

class AppwriteApp : Application() {
    lateinit var client: Client

    override fun onCreate() {
        super.onCreate()
        client = Client(this)
            .setEndpoint("https://[ALAMAT_IP_ATAU_HOST_KAMU]/v1") // Ganti dengan endpoint Appwrite
            .setProject("[PROJECT_ID_KAMU]") // Ganti dengan ID Project CityEvent
            .setSelfSigned(true) // Gunakan true jika masih pakai HTTP/local testing
    }
}