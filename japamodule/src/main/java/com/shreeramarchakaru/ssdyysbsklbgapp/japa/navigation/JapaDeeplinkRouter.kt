package com.shreeramarchakaru.ssdyysbsklbgapp.japa.navigation

import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.JapaCategoryIds

/**
 * Parses legacy `ALL##REDIRECT##…##STARTJAPA` payloads without changing the external format.
 */
object JapaDeeplinkRouter {

    data class StartJapaRoute(
        val categoryId: String,
        val bannerCampaignId: String? = null,
        val openSelectionDirectly: Boolean = true
    )

    fun parseRedirect(linkUrl: String): StartJapaRoute? {
        if (!linkUrl.uppercase().contains("REDIRECT")) return null
        val parts = linkUrl.split("##").map { it.trim() }
        if (parts.size < 4) return null
        val segment = parts[2].uppercase()
        val action = parts[3].uppercase()
        if (action != "STARTJAPA") return null
        val bannerId = parts.getOrNull(4)?.takeIf { it.isNotBlank() }
        val categoryId = when (segment) {
            "SHRISURYANRAYAN", "SHRISURYANARAYAN" -> JapaCategoryIds.SHRI_SURYANARAYAN
            "KRISHNA" -> JapaCategoryIds.KRISHNA
            else -> return null
        }
        return StartJapaRoute(
            categoryId = categoryId,
            bannerCampaignId = bannerId,
            openSelectionDirectly = true
        )
    }
}