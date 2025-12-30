package com.cityevent.di



import android.content.Context

import io.appwrite.Client

import io.appwrite.services.Account

import io.appwrite.services.Databases

import io.appwrite.services.Storage



object AppwriteService {

    lateinit var client: Client

    lateinit var account: Account

    lateinit var databases: Databases

    lateinit var storage: Storage



// ID BUCKET KAMU (Untuk Poster)

    private const val BUCKET_ID = "6943b99a000c16a7841a"

    private const val ENDPOINT = "https://sgp.cloud.appwrite.io/v1"

    private const val PROJECT_ID = "69436cab00355b139063"





    fun init(context: Context) {

        client = Client(context)

            .setEndpoint(ENDPOINT)

            .setProject(PROJECT_ID)

            .setSelfSigned(true)



        account = Account(client)

        databases = Databases(client)

        storage = Storage(client)

    }



// Fungsi Helper untuk mengubah File ID menjadi URL Gambar yang bisa tampil

    fun getImageUrl(fileId: String): String {

        return "$ENDPOINT/storage/buckets/$BUCKET_ID/files/$fileId/view?project=$PROJECT_ID&mode=admin"

    }

}