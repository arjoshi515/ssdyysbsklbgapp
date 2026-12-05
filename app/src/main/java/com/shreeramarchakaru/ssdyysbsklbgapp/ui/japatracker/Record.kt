package com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker

import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaWeeks
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.ParticipantJapaEntity

/** UI / Gson model aligned with [ParticipantJapaEntity]. */
data class Record(
    val regNo: String = "",
    val name: String = "",
    val nameEn: String = "",
    val area: String? = null,
    val gender: String? = null,
    val age: Int? = null,
    val phoneNuEmber: String? = null,
    val w01_01_11_2026: Int = 0,
    val w02_08_11_2026: Int = 0,
    val w03_15_11_2026: Int = 0,
    val w04_22_11_2026: Int = 0,
    val w05_29_11_2026: Int = 0,
    val w06_06_12_2026: Int = 0,
    val w07_13_12_2026: Int = 0,
    val w08_20_12_2026: Int = 0,
    val w09_27_12_2026: Int = 0,
    val w10_03_01_2027: Int = 0,
    val w11_10_01_2027: Int = 0,
    val w12_17_01_2027: Int = 0,
    val w13_24_01_2027: Int = 0,
    val w14_31_01_2027: Int = 0,
    val w15_07_02_2027: Int = 0,
    val w16_13_02_2027: Int = 0,
    val total: Int = 0
) {
    /** Legacy list row label (reg no). */
    val slotNumber: String get() = regNo

    val phone: String get() = phoneNuEmber.orEmpty()

    val japaCount: Int get() = total

    val currentWeekJapa: Int
        get() = weeklyCounts()[KotiJapaWeeks.currentWeekIndex()]

    /** @deprecated Legacy sheet fields — not used with Room. */
    val rowNumber: Int get() = 0

    val ageText: String get() = age?.toString().orEmpty()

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

    fun toEntity(): ParticipantJapaEntity {
        return ParticipantJapaEntity(
            regNo = regNo,
            name = name,
            nameEn = nameEn,
            area = area,
            gender = gender,
            age = age,
            phoneNuEmber = phoneNuEmber,
            w01_01_11_2026 = w01_01_11_2026,
            w02_08_11_2026 = w02_08_11_2026,
            w03_15_11_2026 = w03_15_11_2026,
            w04_22_11_2026 = w04_22_11_2026,
            w05_29_11_2026 = w05_29_11_2026,
            w06_06_12_2026 = w06_06_12_2026,
            w07_13_12_2026 = w07_13_12_2026,
            w08_20_12_2026 = w08_20_12_2026,
            w09_27_12_2026 = w09_27_12_2026,
            w10_03_01_2027 = w10_03_01_2027,
            w11_10_01_2027 = w11_10_01_2027,
            w12_17_01_2027 = w12_17_01_2027,
            w13_24_01_2027 = w13_24_01_2027,
            w14_31_01_2027 = w14_31_01_2027,
            w15_07_02_2027 = w15_07_02_2027,
            w16_13_02_2027 = w16_13_02_2027,
            total = total
        ).withRecalculatedTotal()
    }

    fun withWeeklyCounts(counts: List<Int>): Record {
        require(counts.size == 16)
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
        ).copy(total = counts.sum())
    }

    companion object {
        fun fromEntity(entity: ParticipantJapaEntity): Record {
            val e = entity.withRecalculatedTotal()
            return Record(
                regNo = e.regNo,
                name = e.name,
                nameEn = e.nameEn,
                area = e.area,
                gender = e.gender,
                age = e.age,
                phoneNuEmber = e.phoneNuEmber,
                w01_01_11_2026 = e.w01_01_11_2026,
                w02_08_11_2026 = e.w02_08_11_2026,
                w03_15_11_2026 = e.w03_15_11_2026,
                w04_22_11_2026 = e.w04_22_11_2026,
                w05_29_11_2026 = e.w05_29_11_2026,
                w06_06_12_2026 = e.w06_06_12_2026,
                w07_13_12_2026 = e.w07_13_12_2026,
                w08_20_12_2026 = e.w08_20_12_2026,
                w09_27_12_2026 = e.w09_27_12_2026,
                w10_03_01_2027 = e.w10_03_01_2027,
                w11_10_01_2027 = e.w11_10_01_2027,
                w12_17_01_2027 = e.w12_17_01_2027,
                w13_24_01_2027 = e.w13_24_01_2027,
                w14_31_01_2027 = e.w14_31_01_2027,
                w15_07_02_2027 = e.w15_07_02_2027,
                w16_13_02_2027 = e.w16_13_02_2027,
                total = e.total
            )
        }
    }
}