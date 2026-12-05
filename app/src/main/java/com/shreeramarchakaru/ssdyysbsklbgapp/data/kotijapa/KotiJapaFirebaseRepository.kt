package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import android.content.Context
import com.google.firebase.database.FirebaseDatabase
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.Rtdb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** Firebase Realtime Database only — used by Japa Tracker (no Room). */
class KotiJapaFirebaseRepository(
    private val database: FirebaseDatabase = Rtdb.instance
) {

    private val participantsRef
        get() = database.reference
            .child(ParticipantJapaEntity.RTDB_ROOT)
            .child(ParticipantJapaEntity.RTDB_PARTICIPANTS)

    suspend fun getAllParticipants(): List<ParticipantJapaEntity> = withContext(Dispatchers.IO) {
        val snap = participantsRef.get().await()
        snap.children.mapNotNull { child ->
            child.key?.let { regNo ->
                @Suppress("UNCHECKED_CAST")
                val map = child.value as? Map<String, Any?> ?: return@mapNotNull null
                ParticipantJapaEntity.fromFirebaseMap(regNo, map)
            }
        }.sortedBy { it.regNo }
    }

    suspend fun getByRegNo(regNo: String): ParticipantJapaEntity? = withContext(Dispatchers.IO) {
        val snap = participantsRef.child(regNo).get().await()
        if (!snap.exists()) return@withContext null
        @Suppress("UNCHECKED_CAST")
        val map = snap.value as? Map<String, Any?> ?: return@withContext null
        ParticipantJapaEntity.fromFirebaseMap(regNo, map)
    }

    suspend fun saveParticipant(participant: ParticipantJapaEntity) = withContext(Dispatchers.IO) {
        val row = participant.withRecalculatedTotal()
        participantsRef.child(row.regNo).setValue(row.toFirebaseMap()).await()
    }

    suspend fun findByPhone(phone: String): ParticipantJapaEntity? = withContext(Dispatchers.IO) {
        val digits = phone.filter { it.isDigit() }.takeLast(10)
        if (digits.length < 10) return@withContext null
        getAllParticipants().firstOrNull { entity ->
            val stored = entity.phoneNuEmber.orEmpty().filter { it.isDigit() }
            stored.takeLast(10) == digits
        }
    }

    suspend fun suggestNextRegNo(): String = withContext(Dispatchers.IO) {
        val snap = participantsRef.get().await()
        val max = snap.children.mapNotNull { it.key?.toIntOrNull() }.maxOrNull() ?: 0
        (max + 1).toString().padStart(3, '0')
    }

    companion object {
        @Volatile
        private var instance: KotiJapaFirebaseRepository? = null

        fun getInstance(@Suppress("UNUSED_PARAMETER") context: Context): KotiJapaFirebaseRepository {
            return instance ?: synchronized(this) {
                instance ?: KotiJapaFirebaseRepository().also { instance = it }
            }
        }
    }
}