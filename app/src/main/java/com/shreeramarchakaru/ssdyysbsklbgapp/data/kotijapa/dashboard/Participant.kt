package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard

import androidx.annotation.Keep
import com.google.firebase.database.PropertyName
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.ParticipantJapaEntity

/**
 * Firebase POJO for RTDB `koti_nama_japa_2026/participants/{regNo}`.
 * Mutable fields + defaults for [com.google.firebase.database.DataSnapshot.getValue].
 */
@Suppress("MemberVisibilityCanBePrivate")
@Keep
class Participant {
    var regNo: String = ""
    var name: String = ""
    var nameEn: String = ""
    var area: String = ""
    var gender: String = ""
    var age: Int = 0

    /** RTDB key is usually `phoneNumber`; legacy `phoneNuEmber` still supported when using getValue. */
    @get:PropertyName("phoneNumber")
    @set:PropertyName("phoneNumber")
    var phoneNumber: String = ""

    var total: Int = 0
    var w01_01_11_2026: Int = 0
    var w02_08_11_2026: Int = 0
    var w03_15_11_2026: Int = 0
    var w04_22_11_2026: Int = 0
    var w05_29_11_2026: Int = 0
    var w06_06_12_2026: Int = 0
    var w07_13_12_2026: Int = 0
    var w08_20_12_2026: Int = 0
    var w09_27_12_2026: Int = 0
    var w10_03_01_2027: Int = 0
    var w11_10_01_2027: Int = 0
    var w12_17_01_2027: Int = 0
    var w13_24_01_2027: Int = 0
    var w14_31_01_2027: Int = 0
    var w15_07_02_2027: Int = 0
    var w16_13_02_2027: Int = 0

    fun weeklyCountsMap(): LinkedHashMap<String, Int> {
        val map = LinkedHashMap<String, Int>(ParticipantJapaEntity.WEEK_COLUMN_NAMES.size)
        ParticipantJapaEntity.WEEK_COLUMN_NAMES.forEach { key ->
            map[key] = weekValueForKey(key)
        }
        return map
    }

    fun weekValueAt(index: Int): Int {
        val key = ParticipantJapaEntity.WEEK_COLUMN_NAMES.getOrNull(index) ?: return 0
        return weekValueForKey(key)
    }

    private fun weekValueForKey(key: String): Int = when (key) {
        "w01_01_11_2026" -> w01_01_11_2026
        "w02_08_11_2026" -> w02_08_11_2026
        "w03_15_11_2026" -> w03_15_11_2026
        "w04_22_11_2026" -> w04_22_11_2026
        "w05_29_11_2026" -> w05_29_11_2026
        "w06_06_12_2026" -> w06_06_12_2026
        "w07_13_12_2026" -> w07_13_12_2026
        "w08_20_12_2026" -> w08_20_12_2026
        "w09_27_12_2026" -> w09_27_12_2026
        "w10_03_01_2027" -> w10_03_01_2027
        "w11_10_01_2027" -> w11_10_01_2027
        "w12_17_01_2027" -> w12_17_01_2027
        "w13_24_01_2027" -> w13_24_01_2027
        "w14_31_01_2027" -> w14_31_01_2027
        "w15_07_02_2027" -> w15_07_02_2027
        "w16_13_02_2027" -> w16_13_02_2027
        else -> 0
    }
}