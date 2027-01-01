package com.example.a206690_subozihao_rimaniza_project2.data.cloud

import android.content.Context
import com.example.a206690_subozihao_rimaniza_project2.data.DailyRecord
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** One document of the community feed kept in Firestore. */
data class CommunityRecord(
    val id: String = "",
    val matric: String = "",
    val day: String = "",
    val steps: Int = 0,
    val note: String = ""
)

/**
 * Project 2 - Cloud integration (Firebase Firestore).
 *
 * Collection: community_records
 *   document id : {matric}_{day}_{steps}
 *   fields      : matric, day, steps, note, updatedAt (milliseconds)
 *
 * The document id is built from the row content on purpose: syncing the same
 * list twice updates the same documents instead of creating duplicates.
 */
class FirestoreRepository(context: Context) {

    private val appContext = context.applicationContext

    /**
     * False until the project has a google-services.json and has been rebuilt.
     * The Cloud screen shows an instruction instead of throwing.
     */
    val available: Boolean by lazy {
        try {
            FirebaseApp.getApps(appContext).isNotEmpty() ||
                FirebaseApp.initializeApp(appContext) != null
        } catch (e: Exception) {
            false
        }
    }

    private val db: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    private fun collection() = db.collection("community_records")

    /** Uploads every local row. Returns how many rows were written. */
    suspend fun pushRecords(matric: String, records: List<DailyRecord>): Int =
        withContext(Dispatchers.IO) {
            if (!available) {
                throw IllegalStateException(
                    "Firebase is not configured. Add google-services.json and rebuild."
                )
            }
            if (records.isEmpty()) return@withContext 0
            val batch = db.batch()
            records.forEach { r ->
                val id = "${matric}_${r.day}_${r.steps}".replace('/', '_')
                val doc = collection().document(id)
                batch.set(
                    doc,
                    mapOf(
                        "matric" to matric,
                        "day" to r.day,
                        "steps" to r.steps,
                        "note" to r.note,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
            }
            batch.commit().await()
            records.size
        }

    /** Reads the newest documents from the shared collection. */
    suspend fun fetchCommunity(limit: Long = 20): List<CommunityRecord> =
        withContext(Dispatchers.IO) {
            if (!available) {
                throw IllegalStateException(
                    "Firebase is not configured. Add google-services.json and rebuild."
                )
            }
            collection()
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .await()
                .documents
                .map { d ->
                    CommunityRecord(
                        id = d.id,
                        matric = d.getString("matric") ?: "",
                        day = d.getString("day") ?: "",
                        steps = (d.getLong("steps") ?: 0L).toInt(),
                        note = d.getString("note") ?: ""
                    )
                }
        }
}
