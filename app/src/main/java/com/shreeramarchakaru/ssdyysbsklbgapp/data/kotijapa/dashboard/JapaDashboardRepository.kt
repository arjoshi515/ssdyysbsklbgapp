package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.Rtdb
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.ParticipantJapaEntity
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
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
                try {
                    val list = snapshot.children.mapNotNull { child -> child.toParticipant() }
                        .sortedBy { it.regNo }
                    trySend(list)
                } catch (e: Exception) {
                    LogUtils.logException(e)
                    trySend(emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        participantsRef.addValueEventListener(listener)
        awaitClose { participantsRef.removeEventListener(listener) }
    }

    /**
     * Field-by-field read — safe under R8 (avoids [DataSnapshot.getValue] on [Participant]).
     */
    private fun DataSnapshot.toParticipant(): Participant? {
        if (!exists()) return null
        val key = key ?: return null
        return Participant().apply {
            regNo = child("regNo").asString().ifBlank { key }
            name = child("name").asString()
            nameEn = child("nameEn").asString()
            area = child("area").asString()
            gender = child("gender").asString()
            age = child("age").asInt()
            phoneNumber = listOf("phoneNumber", "phoneNuEmber", "phone")
                .firstNotNullOfOrNull { child(it).asString().takeIf { s -> s.isNotBlank() } }
                .orEmpty()
            total = child("total").asInt()
            ParticipantJapaEntity.WEEK_COLUMN_NAMES.forEach { weekKey ->
                setWeekCount(weekKey, child(weekKey).asInt())
            }
        }
    }

    private fun Participant.setWeekCount(key: String, value: Int) {
        when (key) {
            "w01_01_11_2026" -> w01_01_11_2026 = value
            "w02_08_11_2026" -> w02_08_11_2026 = value
            "w03_15_11_2026" -> w03_15_11_2026 = value
            "w04_22_11_2026" -> w04_22_11_2026 = value
            "w05_29_11_2026" -> w05_29_11_2026 = value
            "w06_06_12_2026" -> w06_06_12_2026 = value
            "w07_13_12_2026" -> w07_13_12_2026 = value
            "w08_20_12_2026" -> w08_20_12_2026 = value
            "w09_27_12_2026" -> w09_27_12_2026 = value
            "w10_03_01_2027" -> w10_03_01_2027 = value
            "w11_10_01_2027" -> w11_10_01_2027 = value
            "w12_17_01_2027" -> w12_17_01_2027 = value
            "w13_24_01_2027" -> w13_24_01_2027 = value
            "w14_31_01_2027" -> w14_31_01_2027 = value
            "w15_07_02_2027" -> w15_07_02_2027 = value
            "w16_13_02_2027" -> w16_13_02_2027 = value
        }
    }

    private fun DataSnapshot.asString(): String =
        getValue(String::class.java).orEmpty()

    private fun DataSnapshot.asInt(): Int {
        val raw = value ?: return 0
        return when (raw) {
            is Number -> raw.toInt()
            is String -> raw.trim().toIntOrNull() ?: 0
            else -> 0
        }
    }
}