package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.Rtdb
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.ParticipantJapaEntity
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class JapaDashboardRepository {

    private val participantsRef =
        Rtdb.instance.reference
            .child(ParticipantJapaEntity.RTDB_ROOT)
            .child(ParticipantJapaEntity.RTDB_PARTICIPANTS)

    fun observeParticipants(): Flow<List<Participant>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { child -> child.toParticipant() }
                    .sortedBy { it.regNo }
                trySend(list)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        participantsRef.addValueEventListener(listener)
        awaitClose { participantsRef.removeEventListener(listener) }
    }

    private fun DataSnapshot.toParticipant(): Participant? {
        val key = key ?: return null
        val parsed = getValue(Participant::class.java) ?: return null
        if (parsed.regNo.isBlank()) {
            parsed.regNo = key
        }
        return parsed
    }
}