package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import com.shreeramarchakaru.ssdyysbsklbgapp.utils.SimpleXlsxWriter
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.SimpleXlsxWriter.CellValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class KotiParticipantsXlsxExporter(
    private val firebaseRepository: KotiJapaFirebaseRepository
) {

    class NoParticipantsException : Exception("No participant records")

    suspend fun exportXlsx(): ByteArray = withContext(Dispatchers.IO) {
        val participants = firebaseRepository.getAllParticipants()
        if (participants.isEmpty()) {
            throw NoParticipantsException()
        }
        val rows = participants.map { it.toExportRow() }
        SimpleXlsxWriter.writeSheet(
            sheetName = "Participants",
            headers = EXPORT_COLUMN_NAMES,
            rows = rows
        )
    }

    private fun ParticipantJapaEntity.toExportRow(): List<CellValue> {
        val weeks = weeklyCounts()
        return listOf(
            CellValue.Text(regNo),
            CellValue.Text(name),
            CellValue.Text(nameEn),
            textOrEmpty(area),
            textOrEmpty(gender),
            age?.let { CellValue.Numeric(it) } ?: CellValue.Empty,
            textOrEmpty(phoneNuEmber)
        ) + weeks.map { CellValue.Numeric(it) } + listOf(CellValue.Numeric(total))
    }

    private fun textOrEmpty(value: String?): CellValue =
        if (value.isNullOrBlank()) CellValue.Empty else CellValue.Text(value)

    companion object {
        const val FILE_NAME = "koti_nama_japa_2026_participants.xlsx"

        val EXPORT_COLUMN_NAMES: List<String> = listOf(
            "regNo",
            "name",
            "nameEn",
            "area",
            "gender",
            "age",
            "phoneNumber"
        ) + ParticipantJapaEntity.WEEK_COLUMN_NAMES + listOf("total")
    }
}