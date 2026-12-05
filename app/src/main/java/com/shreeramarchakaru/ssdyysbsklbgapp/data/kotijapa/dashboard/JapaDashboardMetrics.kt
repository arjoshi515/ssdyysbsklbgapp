package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.dashboard

import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.KotiJapaWeeks
import com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa.ParticipantJapaEntity
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max

object JapaDashboardMetrics {

    const val KOTI_TARGET = 10_000_000L

    private val WEEK_KEYS = ParticipantJapaEntity.WEEK_COLUMN_NAMES
    private val MONTH_SHORT = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun shortWeekLabel(columnName: String): String {
        val parts = columnName.split('_')
        if (parts.size < 4) return columnName
        val day = parts[parts.size - 3].toIntOrNull() ?: return columnName
        val month = parts[parts.size - 2].toIntOrNull()?.minus(1) ?: return columnName
        val mon = MONTH_SHORT.getOrElse(month) { "?" }
        return String.format(Locale.US, "%02d %s", day, mon)
    }

    fun weekChipLabel(index: Int): String =
        "w%02d".format(Locale.US, index + 1)

    fun formatIndianNumber(value: Long): String =
        NumberFormat.getNumberInstance(Locale("en", "IN")).format(value)

    fun compute(participants: List<Participant>, selectedWeekIndex: Int): JapaDashboardUiState {
        if (participants.isEmpty()) {
            return JapaDashboardUiState(
                isLoading = false,
                isEmpty = true,
                selectedWeekIndex = selectedWeekIndex.coerceIn(0, WEEK_KEYS.lastIndex)
            )
        }

        val grandTotal = participants.sumOf { it.total.toLong() }
        val progress = (grandTotal.toFloat() / KOTI_TARGET).coerceIn(0f, 1f)

        val weekTotals = IntArray(WEEK_KEYS.size)
        val weekActiveCounts = IntArray(WEEK_KEYS.size)
        participants.forEach { p ->
            WEEK_KEYS.indices.forEach { i ->
                val v = p.weekValueAt(i)
                weekTotals[i] += v
                if (v > 0) weekActiveCounts[i]++
            }
        }
        val bestWeekIndex = weekTotals.indices.maxByOrNull { weekTotals[it] } ?: 0

        val topOverall = participants.maxByOrNull { it.total }

        val weeklyBarValues = weekTotals.toList()
        val weeklyBarLabels = WEEK_KEYS.map { shortWeekLabel(it) }

        val genderJapa = mutableMapOf("M" to 0L, "F" to 0L)
        val genderPeople = mutableMapOf("M" to 0, "F" to 0)
        participants.forEach { p ->
            when (p.gender.uppercase(Locale.US)) {
                "M" -> {
                    genderJapa["M"] = genderJapa.getValue("M") + p.total
                    genderPeople["M"] = genderPeople.getValue("M") + 1
                }
                "F" -> {
                    genderJapa["F"] = genderJapa.getValue("F") + p.total
                    genderPeople["F"] = genderPeople.getValue("F") + 1
                }
            }
        }
        val genderSlices = buildList {
            genderJapa.forEach { (g, japa) ->
                if (japa > 0 || genderPeople[g]!! > 0) {
                    add(
                        PieSlice(
                            label = if (g == "M") "Male" else "Female",
                            value = japa.toFloat(),
                            subtitle = "${genderPeople[g]} participants"
                        )
                    )
                }
            }
        }

        val areaTotals = mutableMapOf<String, Long>()
        participants.forEach { p ->
            val area = p.area.trim().ifBlank { "Unspecified" }
            areaTotals[area] = areaTotals.getOrDefault(area, 0L) + p.total
        }
        val areaSorted = areaTotals.entries.sortedByDescending { it.value }
        val top5 = areaSorted.take(5)
        val othersSum = areaSorted.drop(5).sumOf { it.value }
        val areaSlices = buildList {
            top5.forEach { (area, sum) ->
                add(PieSlice(label = area, value = sum.toFloat()))
            }
            if (othersSum > 0) {
                add(PieSlice(label = "Others", value = othersSum.toFloat()))
            }
        }

        val ageBuckets = linkedMapOf(
            "<18" to 0L,
            "18–35" to 0L,
            "36–60" to 0L,
            "60+" to 0L
        )
        participants.forEach { p ->
            val bucket = when {
                p.age < 18 -> "<18"
                p.age <= 35 -> "18–35"
                p.age <= 60 -> "36–60"
                else -> "60+"
            }
            ageBuckets[bucket] = ageBuckets.getValue(bucket) + p.total
        }
        val ageSlices = ageBuckets.map { (label, sum) ->
            PieSlice(label = label, value = sum.toFloat())
        }.filter { it.value > 0f }

        val top10 = participants
            .sortedByDescending { it.total }
            .take(10)
        val maxTop = top10.firstOrNull()?.total ?: 1
        val top10Rows = top10.mapIndexed { index, p ->
            LeaderboardRow(
                rank = index + 1,
                name = p.name.ifBlank { p.nameEn },
                nameEn = p.nameEn,
                area = p.area.trim().ifBlank { "—" },
                total = p.total,
                progressFraction = p.total.toFloat() / max(maxTop, 1)
            )
        }

        val weekIdx = selectedWeekIndex.coerceIn(0, WEEK_KEYS.lastIndex)
        val weeklyTop = participants
            .map { it to it.weekValueAt(weekIdx) }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(5)
        val weekMax = weeklyTop.firstOrNull()?.second ?: 0
        val weeklyTopRows = weeklyTop.mapIndexed { index, (p, score) ->
            LeaderboardRow(
                rank = index + 1,
                name = p.name.ifBlank { p.nameEn },
                nameEn = p.nameEn,
                area = p.area.trim().ifBlank { "—" },
                total = score,
                progressFraction = score.toFloat() / max(weekMax, 1)
            )
        }

        return JapaDashboardUiState(
            isLoading = false,
            isEmpty = false,
            grandTotal = grandTotal,
            grandTotalFormatted = formatIndianNumber(grandTotal),
            kotiProgress = progress,
            participantCount = participants.size,
            bestWeekLabel = shortWeekLabel(WEEK_KEYS[bestWeekIndex]),
            bestWeekTotal = weekTotals[bestWeekIndex],
            bestWeekActiveCount = weekActiveCounts[bestWeekIndex],
            topContributorName = topOverall?.let {
                it.name.ifBlank { it.nameEn }.ifBlank { it.regNo }
            }.orEmpty(),
            topContributorTotal = topOverall?.total ?: 0,
            weeklyBarValues = weeklyBarValues,
            weeklyBarLabels = weeklyBarLabels,
            genderPieSlices = genderSlices,
            genderCenterTotal = formatIndianNumber(grandTotal),
            areaPieSlices = areaSlices,
            agePieSlices = ageSlices,
            top10Overall = top10Rows,
            selectedWeekIndex = weekIdx,
            weeklyTop5 = weeklyTopRows,
            weeklyHighScore = weekMax,
            selectedWeekLabel = shortWeekLabel(WEEK_KEYS[weekIdx])
        )
    }

    fun defaultSelectedWeek(): Int = KotiJapaWeeks.currentWeekIndex()
}

data class PieSlice(
    val label: String,
    val value: Float,
    val subtitle: String = ""
)

data class LeaderboardRow(
    val rank: Int,
    val name: String,
    val nameEn: String,
    val area: String,
    val total: Int,
    val progressFraction: Float
)

data class JapaDashboardUiState(
    val isLoading: Boolean = true,
    val isEmpty: Boolean = false,
    val error: String? = null,
    val grandTotal: Long = 0L,
    val grandTotalFormatted: String = "0",
    val kotiProgress: Float = 0f,
    val participantCount: Int = 0,
    val bestWeekLabel: String = "",
    val bestWeekTotal: Int = 0,
    val bestWeekActiveCount: Int = 0,
    val topContributorName: String = "",
    val topContributorTotal: Int = 0,
    val weeklyBarValues: List<Int> = emptyList(),
    val weeklyBarLabels: List<String> = emptyList(),
    val genderPieSlices: List<PieSlice> = emptyList(),
    val genderCenterTotal: String = "0",
    val areaPieSlices: List<PieSlice> = emptyList(),
    val agePieSlices: List<PieSlice> = emptyList(),
    val top10Overall: List<LeaderboardRow> = emptyList(),
    val selectedWeekIndex: Int = 0,
    val selectedWeekLabel: String = "",
    val weeklyTop5: List<LeaderboardRow> = emptyList(),
    val weeklyHighScore: Int = 0
)