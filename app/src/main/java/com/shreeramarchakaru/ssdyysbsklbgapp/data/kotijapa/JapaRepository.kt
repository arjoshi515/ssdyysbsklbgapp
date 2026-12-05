package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import android.content.Context
import com.google.firebase.database.FirebaseDatabase
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.Rtdb
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class JapaRepository(
    private val dao: JapaDao,
    private val database: FirebaseDatabase = Rtdb.instance
) {

    data class UpsertResult(
        val savedLocally: Boolean = true,
        val syncedToCloud: Boolean = false,
        val cloudError: String? = null
    )

    data class SyncResult(
        val importedCount: Int = 0,
        val cloudError: String? = null
    )

    fun getAll(): Flow<List<ParticipantJapaEntity>> = dao.getAll()

    fun search(query: String): Flow<List<ParticipantJapaEntity>> = dao.search(query.trim())

    fun getGrandTotal(): Flow<Int> = dao.getGrandTotal()

    suspend fun upsert(participant: ParticipantJapaEntity): UpsertResult = withContext(Dispatchers.IO) {
        val row = participant.withRecalculatedTotal()
        dao.upsert(row)
        try {
            pushToFirebase(row)
            UpsertResult(savedLocally = true, syncedToCloud = true)
        } catch (e: Exception) {
            LogUtils.logException(e)
            UpsertResult(
                savedLocally = true,
                syncedToCloud = false,
                cloudError = e.message ?: "Cloud sync failed"
            )
        }
    }

    suspend fun getAllOnce(): List<ParticipantJapaEntity> = withContext(Dispatchers.IO) {
        dao.getAllOnce()
    }

    suspend fun findByPhone(phone: String): ParticipantJapaEntity? = withContext(Dispatchers.IO) {
        val digits = phone.filter { it.isDigit() }.takeLast(10)
        if (digits.length < 10) return@withContext null
        dao.findByPhoneDigits(digits)
    }

    suspend fun suggestNextRegNo(): String = withContext(Dispatchers.IO) {
        val max = dao.maxRegNoNumeric() ?: 0
        (max + 1).toString().padStart(3, '0')
    }

    suspend fun syncFromFirebase(): SyncResult = withContext(Dispatchers.IO) {
        try {
            val snap = database.reference
                .child(ParticipantJapaEntity.RTDB_ROOT)
                .child(ParticipantJapaEntity.RTDB_PARTICIPANTS)
                .get()
                .await()
            val rows = snap.children.mapNotNull { child ->
                child.key?.let { regNo ->
                    @Suppress("UNCHECKED_CAST")
                    val map = child.value as? Map<String, Any?> ?: return@mapNotNull null
                    ParticipantJapaEntity.fromFirebaseMap(regNo, map)
                }
            }
            if (rows.isNotEmpty()) {
                dao.upsertAll(rows.map { it.withRecalculatedTotal() })
            }
            SyncResult(importedCount = rows.size)
        } catch (e: Exception) {
            LogUtils.logException(e)
            SyncResult(importedCount = 0, cloudError = e.message)
        }
    }

    private suspend fun pushToFirebase(row: ParticipantJapaEntity) {
        database.reference
            .child(ParticipantJapaEntity.RTDB_ROOT)
            .child(ParticipantJapaEntity.RTDB_PARTICIPANTS)
            .child(row.regNo)
            .setValue(row.toFirebaseMap())
            .await()
    }

    companion object {
        @Volatile
        private var instance: JapaRepository? = null

        fun getInstance(context: Context): JapaRepository {
            return instance ?: synchronized(this) {
                val db = AppDatabase.getInstance(context.applicationContext)
                instance ?: JapaRepository(db.japaDao()).also { instance = it }
            }
        }
    }
}