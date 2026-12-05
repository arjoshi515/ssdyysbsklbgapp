package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.Rtdb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** Firebase Realtime Database only — used by [com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker.MainJapaTrackerActivity]. */
object JapaTrackerFirebaseRepository {

    private val participantsRef
        get() = Rtdb.instance.reference
            .child(ParticipantJapaEntity.RTDB_ROOT)
            .child(ParticipantJapaEntity.RTDB_PARTICIPANTS)

    suspend fun fetchAll(): List<ParticipantJapaEntity> = withContext(Dispatchers.IO) {
        val snap = participantsRef.get().await()
        snap.children.mapNotNull { child ->
            child.key?.let { regNo ->
                @Suppress("UNCHECKED_CAST")
                val map = child.value as? Map<String, Any?> ?: return@mapNotNull null
                ParticipantJapaEntity.fromFirebaseMap(regNo, map)
            }
        }.sortedBy { it.regNo }
    }

    suspend fun suggestNextRegNo(): String = withContext(Dispatchers.IO) {
        val snap = participantsRef.get().await()
        var max = 0
        for (child in snap.children) {
            val n = child.key?.toIntOrNull() ?: continue
            if (n > max) max = n
        }
        (max + 1).toString().padStart(3, '0')
    }

    suspend fun save(participant: ParticipantJapaEntity) = withContext(Dispatchers.IO) {
        val row = participant.withRecalculatedTotal()
        participantsRef.child(row.regNo).setValue(row.toFirebaseMap()).await()
    }
}