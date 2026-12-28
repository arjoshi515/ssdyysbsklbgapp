package com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase

/**
 * RTDB `app_config/japa_categories[]` — category list, titles, and mantra text for the Japa flow.
 */
data class JapaCategoryConfigItem(
    val id: String = "",
    val title: String = "",
    val japaTitle: String = "",
    val japaMantra: String = "",
    val targetCount: Int = 1008,
    val isEnabled: Boolean = true,
    val sortOrder: Int = 0,
    val deepLinkKey: String = "",
    val source: String = "firebase"
) {
    fun toFirebaseMap(): Map<String, Any?> {
        val map = linkedMapOf<String, Any?>(
            "id" to id,
            "title" to title,
            "source" to source.ifBlank { "firebase" },
            "isEnabled" to isEnabled,
            "sortOrder" to sortOrder
        )
        if (japaTitle.isNotBlank()) map["japaTitle"] = japaTitle
        if (japaMantra.isNotBlank()) map["japaMantra"] = japaMantra
        if (targetCount > 0) map["targetCount"] = targetCount
        if (deepLinkKey.isNotBlank()) map["deepLinkKey"] = deepLinkKey
        return map
    }
}

object JapaCategoryConfigDefaults {
    fun categories(): List<JapaCategoryConfigItem> = listOf(
        JapaCategoryConfigItem(
            id = "shri_suryanarayan",
            title = "Shri Suryanarayan Nama Japa",
            japaTitle = "ಶ್ರೀ ಸೂರ್ಯನಾರಾಯಣ ನಾಮ ಜಪ",
            japaMantra = "ಓಂ ಶ್ರೀ ಸೂರ್ಯನಾರಾಯಣಾಯ ನಮಃ",
            targetCount = 1008,
            source = "default",
            isEnabled = true,
            sortOrder = 1,
            deepLinkKey = "SHRISURYANRAYAN"
        ),
        JapaCategoryConfigItem(
            id = "custom_japa",
            title = "Custom Japa",
            source = "default",
            isEnabled = true,
            sortOrder = 2
        ),
        JapaCategoryConfigItem(
            id = "krishna",
            title = "Krishna Japa",
            japaTitle = "Krishna Nama Japa",
            japaMantra = "ಓಂ ನಮೋ ಭಗವತೇ ವಾಸುದೇವಾಯ",
            targetCount = 1008,
            source = "firebase",
            isEnabled = true,
            sortOrder = 3,
            deepLinkKey = "KRISHNA"
        )
    )
}