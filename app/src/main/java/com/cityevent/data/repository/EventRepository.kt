package com.cityevent.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.cityevent.data.model.EventModel
import com.cityevent.di.AppwriteService
import io.appwrite.ID
import io.appwrite.Query
import io.appwrite.models.InputFile
import java.io.File
import java.io.FileOutputStream

class EventRepository {
    private val db = AppwriteService.databases
    private val storage = AppwriteService.storage

    // --- KONFIGURASI ID APPWRITE ---
    // Pastikan ID ini sesuai dengan Console Appwrite kamu
    private val dbId = "694373ab0039ce523e99"
    private val colEvents = "events"
    private val colSaved = "saved_events"      // Collection BARU untuk simpan like
    private val bucketId = "6943b99a000c16a7841a"           // Bucket ID untuk gambar

    // ==========================================
    // ❤️ FITUR SAVED / BOOKMARK
    // ==========================================

    // 1. Cek apakah user sudah melike event ini?
    suspend fun isBookmarked(userId: String, eventId: String): Boolean {
        return try {
            val docs = db.listDocuments(
                databaseId = dbId,
                collectionId = colSaved,
                queries = listOf(
                    Query.equal("user_id", userId),
                    Query.equal("event_id", eventId)
                )
            )
            docs.total > 0
        } catch (e: Exception) {
            Log.e("REPO_CHECK", "Error checking bookmark: ${e.message}")
            false
        }
    }

    // 2. Toggle: Kalau ada -> Hapus, Kalau tidak ada -> Simpan
    suspend fun toggleBookmark(userId: String, eventId: String): Boolean {
        return try {
            // Cek dulu apakah sudah ada
            val docs = db.listDocuments(
                databaseId = dbId,
                collectionId = colSaved,
                queries = listOf(
                    Query.equal("user_id", userId),
                    Query.equal("event_id", eventId)
                )
            )

            if (docs.total > 0) {
                // SUDAH ADA -> HAPUS (Unsave)
                val docId = docs.documents[0].id
                db.deleteDocument(dbId, colSaved, docId)
                Log.d("REPO_TOGGLE", "Removed bookmark: $docId")
                false // Return false (Status jadi inactive)
            } else {
                // BELUM ADA -> SIMPAN (Save)
                db.createDocument(
                    databaseId = dbId,
                    collectionId = colSaved,
                    documentId = ID.unique(),
                    data = mapOf(
                        "user_id" to userId,
                        "event_id" to eventId
                    )
                )
                Log.d("REPO_TOGGLE", "Saved bookmark for User: $userId Event: $eventId")
                true // Return true (Status jadi active)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("REPO_TOGGLE", "Error toggling: ${e.message}")
            false
        }
    }

    // 3. Ambil Semua Event yang Disimpan User
    suspend fun getSavedEvents(userId: String): List<EventModel> {
        return try {
            Log.d("REPO_FETCH", "Fetching saved events for user: $userId")

            // A. Ambil daftar ID dari collection 'saved_events'
            val savedDocs = db.listDocuments(
                databaseId = dbId,
                collectionId = colSaved,
                queries = listOf(Query.equal("user_id", userId))
            )

            if (savedDocs.total == 0L) {
                Log.d("REPO_FETCH", "No saved events found.")
                return emptyList()
            }

            // Ambil list event_id saja
            val eventIds = savedDocs.documents.map { it.data["event_id"].toString() }
            Log.d("REPO_FETCH", "Found Event IDs: $eventIds")

            // B. Ambil detail event dari collection 'events' berdasarkan ID tadi
            // Query.equal("$id", [list]) itu seperti "WHERE id IN (...)"
            val eventsDocs = db.listDocuments(
                databaseId = dbId,
                collectionId = colEvents,
                queries = listOf(Query.equal("\$id", eventIds))
            )

            // Mapping ke EventModel
            eventsDocs.documents.map { doc ->
                EventModel(
                    id = doc.id,
                    title = doc.data["title"].toString(),
                    description = doc.data["description"].toString(),
                    date = doc.data["date"].toString(),
                    locationName = doc.data["location_name"].toString(),
                    mapsLink = doc.data["maps_link"]?.toString() ?: "",
                    category = doc.data["category"].toString(),
                    posterId = doc.data["poster_id"].toString(),
                    createdBy = doc.data["created_by"].toString()
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("REPO_FETCH", "Error fetching saved: ${e.message}")
            emptyList()
        }
    }

    // ==========================================
    // 📂 FITUR CRUD STANDAR (TETAP ADA)
    // ==========================================

    suspend fun uploadPoster(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val file = File(context.cacheDir, "temp_poster.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)

            val result = storage.createFile(
                bucketId = bucketId,
                fileId = ID.unique(),
                file = InputFile.fromFile(file)
            )
            inputStream?.close()
            outputStream.close()
            result.id
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun createEvent(event: EventModel): Boolean {
        return try {
            db.createDocument(
                databaseId = dbId,
                collectionId = colEvents,
                documentId = ID.unique(),
                data = mapOf(
                    "title" to event.title,
                    "description" to event.description,
                    "date" to event.date,
                    "location_name" to event.locationName,
                    "maps_link" to event.mapsLink,
                    "category" to event.category,
                    "poster_id" to event.posterId,
                    "created_by" to event.createdBy
                )
            )
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getAllEvents(): List<EventModel> {
        return try {
            val response = db.listDocuments(databaseId = dbId, collectionId = colEvents)
            response.documents.map { doc ->
                EventModel(
                    id = doc.id,
                    title = doc.data["title"].toString(),
                    description = doc.data["description"].toString(),
                    date = doc.data["date"].toString(),
                    locationName = doc.data["location_name"].toString(),
                    mapsLink = doc.data["maps_link"]?.toString() ?: "",
                    category = doc.data["category"].toString(),
                    posterId = doc.data["poster_id"].toString(),
                    createdBy = doc.data["created_by"].toString()
                )
            }
        } catch (e: Exception) { emptyList() }
    }

    suspend fun getEventById(eventId: String): EventModel? {
        return try {
            val doc = db.getDocument(databaseId = dbId, collectionId = colEvents, documentId = eventId)
            EventModel(
                id = doc.id,
                title = doc.data["title"].toString(),
                description = doc.data["description"].toString(),
                date = doc.data["date"].toString(),
                locationName = doc.data["location_name"].toString(),
                mapsLink = doc.data["maps_link"]?.toString() ?: "",
                category = doc.data["category"].toString(),
                posterId = doc.data["poster_id"].toString(),
                createdBy = doc.data["created_by"].toString()
            )
        } catch (e: Exception) { null }
    }

    suspend fun deleteEvent(eventId: String): Boolean {
        return try {
            db.deleteDocument(databaseId = dbId, collectionId = colEvents, documentId = eventId)
            true
        } catch (e: Exception) { false }
    }
}