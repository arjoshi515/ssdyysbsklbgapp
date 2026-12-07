package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker.Record

/** RTDB `koti_nama_japa_2026/config/whatsapp`. */
data class JapaTrackerWhatsAppConfig(
    /** Used after save success / auto-redirect. RTDB key: `message_template`. */
    val messageTemplate: String,
    /** Used when tapping WhatsApp on a list row. RTDB key: `message_template_list`. */
    val listMessageTemplate: String,
    val autoRedirectAfterSave: Boolean
) {
    companion object {
        const val RTDB_CONFIG_ROOT = "koti_nama_japa_2026"
        const val RTDB_WHATSAPP_PATH = "config/whatsapp"

        val DEFAULT_TEMPLATE: String = """
🙏 ನೋಂದಣಿ ಸಂಖ್ಯೆ: <RegNo>
📿 ಈವರೆಗಿನ ನಿಮ್ಮ ಒಟ್ಟು ಜಪ ಸಂಖ್ಯೆ: <Total>

🌞 ಸನಾತನಿ <Name> ಆದ ನೀವು, ಭಗವಾನ್ ಶ್ರೀ ಸೂರ್ಯನಾರಾಯಣ ದೇವರ ಕೋಟಿ ನಾಮ ಜಪ ಯಜ್ಞ–2026 ರಲ್ಲಿ ಭಾಗವಹಿಸಿರುವುದಕ್ಕೆ 🙏

ಶ್ರೀ ಯೋಗೀಶ್ವರ ಯಾಜ್ಞವಲ್ಕ್ಯ ಸೇವಾ ಸಮಿತಿ, ಶ್ರೀ ಸೂರ್ಯನಾರಾಯಣ ಮಂದಿರ, ಕಲಬುರಗಿ ಇವರು ನಿಮಗೆ ಹೃದಯಪೂರ್ವಕ ಧನ್ಯವಾದಗಳನ್ನು ಅರ್ಪಿಸುತ್ತಾರೆ. 🌺✨

ನಿಮ್ಮ ಜಪ ಸಾಧನೆಯು ನಿಮಗೆ ಆರೋಗ್ಯ, ಸಂತೋಷ, ಶಾಂತಿ ಮತ್ತು ಸಮೃದ್ಧಿಯನ್ನು ತರಲಿ. 🙏🌞
        """.trimIndent()

        val DEFAULT_LIST_TEMPLATE: String = """
ನಮಸ್ಕಾರ <Name> 🙏
ನೋಂದಣಿ ಸಂಖ್ಯೆ: <RegNo>
ಈವರೆಗಿನ ಒಟ್ಟು ಜಪ: <Total>

ಕೋಟಿ ನಾಮ ಜಪ ಯಜ್ಞ–2026 ರಲ್ಲಿ ಭಾಗವಹಿಸಿದ್ದಕ್ಕೆ ಧನ್ಯವಾದಗಳು.
— ಶ್ರೀ ಸೂರ್ಯನಾರಾಯಣ ಮಂದಿರ, ಕಲಬುರಗಿ
        """.trimIndent()

        val DEFAULT = JapaTrackerWhatsAppConfig(
            messageTemplate = DEFAULT_TEMPLATE,
            listMessageTemplate = DEFAULT_LIST_TEMPLATE,
            autoRedirectAfterSave = false
        )

        /** Turns literal `\n` / `\r\n` from Firebase or admin paste into real line breaks. */
        fun decodeNewlines(raw: String): String =
            raw.replace("\\r\\n", "\n")
                .replace("\\n", "\n")
                .replace("\\r", "\n")

        fun formatMessage(template: String, record: Record): String {
            val normalized = decodeNewlines(template)
            val name = record.name.ifBlank { record.nameEn }.ifBlank { "—" }
            return normalized
                .replace("<RegNo>", record.regNo, ignoreCase = true)
                .replace("<Total>", record.total.toString(), ignoreCase = true)
                .replace("<Name>", name, ignoreCase = true)
        }
    }
}