package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Flat participant row for Koti Nama Japa Yagna 2026 (`participants_japa`).
 * Weekly columns match RTDB keys under `koti_nama_japa_2026/participants/{regNo}`.
 */
@Entity(tableName = "participants_japa")
data class ParticipantJapaEntity(
    @PrimaryKey
    val regNo: String,
    val name: String,
    val nameEn: String,
    val area: String? = null,
    val gender: String? = null,
    val age: Int? = null,
    @ColumnInfo(name = "phoneNuEmber")
    val phoneNuEmber: String? = null,
    @ColumnInfo(name = "w01_01_11_2026") val w01_01_11_2026: Int = 0,
    @ColumnInfo(name = "w02_08_11_2026") val w02_08_11_2026: Int = 0,
    @ColumnInfo(name = "w03_15_11_2026") val w03_15_11_2026: Int = 0,
    @ColumnInfo(name = "w04_22_11_2026") val w04_22_11_2026: Int = 0,
    @ColumnInfo(name = "w05_29_11_2026") val w05_29_11_2026: Int = 0,
    @ColumnInfo(name = "w06_06_12_2026") val w06_06_12_2026: Int = 0,
    @ColumnInfo(name = "w07_13_12_2026") val w07_13_12_2026: Int = 0,
    @ColumnInfo(name = "w08_20_12_2026") val w08_20_12_2026: Int = 0,
    @ColumnInfo(name = "w09_27_12_2026") val w09_27_12_2026: Int = 0,
    @ColumnInfo(name = "w10_03_01_2027") val w10_03_01_2027: Int = 0,
    @ColumnInfo(name = "w11_10_01_2027") val w11_10_01_2027: Int = 0,
    @ColumnInfo(name = "w12_17_01_2027") val w12_17_01_2027: Int = 0,
    @ColumnInfo(name = "w13_24_01_2027") val w13_24_01_2027: Int = 0,
    @ColumnInfo(name = "w14_31_01_2027") val w14_31_01_2027: Int = 0,
    @ColumnInfo(name = "w15_07_02_2027") val w15_07_02_2027: Int = 0,
    @ColumnInfo(name = "w16_13_02_2027") val w16_13_02_2027: Int = 0,
    val total: Int = 0
) {

    /** Sum of all 16 weekly count columns. */
    fun computedTotal(): Int = weeklyCounts().sum()

    /** Returns a copy with [total] set from [computedTotal] — use before Room upsert / Firebase push. */
    fun withRecalculatedTotal(): ParticipantJapaEntity = copy(total = computedTotal())

    fun weeklyCounts(): List<Int> = listOf(
        w01_01_11_2026,
        w02_08_11_2026,
        w03_15_11_2026,
        w04_22_11_2026,
        w05_29_11_2026,
        w06_06_12_2026,
        w07_13_12_2026,
        w08_20_12_2026,
        w09_27_12_2026,
        w10_03_01_2027,
        w11_10_01_2027,
        w12_17_01_2027,
        w13_24_01_2027,
        w14_31_01_2027,
        w15_07_02_2027,
        w16_13_02_2027
    )

    fun withWeeklyCounts(counts: List<Int>): ParticipantJapaEntity {
        require(counts.size == WEEK_COLUMN_NAMES.size) {
            "Expected ${WEEK_COLUMN_NAMES.size} weekly values"
        }
        return copy(
            w01_01_11_2026 = counts[0],
            w02_08_11_2026 = counts[1],
            w03_15_11_2026 = counts[2],
            w04_22_11_2026 = counts[3],
            w05_29_11_2026 = counts[4],
            w06_06_12_2026 = counts[5],
            w07_13_12_2026 = counts[6],
            w08_20_12_2026 = counts[7],
            w09_27_12_2026 = counts[8],
            w10_03_01_2027 = counts[9],
            w11_10_01_2027 = counts[10],
            w12_17_01_2027 = counts[11],
            w13_24_01_2027 = counts[12],
            w14_31_01_2027 = counts[13],
            w15_07_02_2027 = counts[14],
            w16_13_02_2027 = counts[15]
        ).withRecalculatedTotal()
    }

    fun toFirebaseMap(): Map<String, Any?> {
        val map = linkedMapOf<String, Any?>(
            "regNo" to regNo,
            "name" to name,
            "nameEn" to nameEn,
            "area" to area,
            "gender" to gender,
            "age" to age,
            "phoneNumber" to phoneNuEmber,
            // Legacy key kept so older builds / imports still see the field
            "phoneNuEmber" to phoneNuEmber,
            "total" to computedTotal()
        )
        WEEK_COLUMN_NAMES.forEachIndexed { index, key ->
            map[key] = weeklyCounts()[index]
        }
        return map
    }

    companion object {
        const val RTDB_ROOT = "koti_nama_japa_2026"
        const val RTDB_PARTICIPANTS = "participants"

        val WEEK_COLUMN_NAMES: List<String> = listOf(
            "w01_01_11_2026",
            "w02_08_11_2026",
            "w03_15_11_2026",
            "w04_22_11_2026",
            "w05_29_11_2026",
            "w06_06_12_2026",
            "w07_13_12_2026",
            "w08_20_12_2026",
            "w09_27_12_2026",
            "w10_03_01_2027",
            "w11_10_01_2027",
            "w12_17_01_2027",
            "w13_24_01_2027",
            "w14_31_01_2027",
            "w15_07_02_2027",
            "w16_13_02_2027"
        )

        val WEEK_LABELS: List<String> = listOf(
            "W1 01-11-2026",
            "W2 08-11-2026",
            "W3 15-11-2026",
            "W4 22-11-2026",
            "W5 29-11-2026",
            "W6 06-12-2026",
            "W7 13-12-2026",
            "W8 20-12-2026",
            "W9 27-12-2026",
            "W10 03-01-2027",
            "W11 10-01-2027",
            "W12 17-01-2027",
            "W13 24-01-2027",
            "W14 31-01-2027",
            "W15 07-02-2027",
            "W16 13-02-2027"
        )

        /** RTDB may use `phoneNumber` (current) or legacy `phoneNuEmber` / `phone`. */
        fun phoneFromFirebaseMap(raw: Map<String, Any?>): String? {
            fun str(key: String): String? = raw[key]?.toString()?.takeIf { it.isNotBlank() }
            return str("phoneNumber") ?: str("phoneNuEmber") ?: str("phone")
        }

        @Suppress("UNCHECKED_CAST")
        fun fromFirebaseMap(regNo: String, raw: Map<String, Any?>): ParticipantJapaEntity {
            fun intVal(key: String): Int = (raw[key] as? Number)?.toInt() ?: 0
            fun str(key: String): String? = raw[key]?.toString()?.takeIf { it.isNotBlank() }
            val weeks = WEEK_COLUMN_NAMES.map { intVal(it) }
            return ParticipantJapaEntity(
                regNo = str("regNo") ?: regNo,
                name = str("name").orEmpty(),
                nameEn = str("nameEn").orEmpty(),
                area = str("area"),
                gender = str("gender"),
                age = (raw["age"] as? Number)?.toInt(),
                phoneNuEmber = phoneFromFirebaseMap(raw),
                w01_01_11_2026 = weeks[0],
                w02_08_11_2026 = weeks[1],
                w03_15_11_2026 = weeks[2],
                w04_22_11_2026 = weeks[3],
                w05_29_11_2026 = weeks[4],
                w06_06_12_2026 = weeks[5],
                w07_13_12_2026 = weeks[6],
                w08_20_12_2026 = weeks[7],
                w09_27_12_2026 = weeks[8],
                w10_03_01_2027 = weeks[9],
                w11_10_01_2027 = weeks[10],
                w12_17_01_2027 = weeks[11],
                w13_24_01_2027 = weeks[12],
                w14_31_01_2027 = weeks[13],
                w15_07_02_2027 = weeks[14],
                w16_13_02_2027 = weeks[15],
                total = intVal("total")
            ).withRecalculatedTotal()
        }
    }
}