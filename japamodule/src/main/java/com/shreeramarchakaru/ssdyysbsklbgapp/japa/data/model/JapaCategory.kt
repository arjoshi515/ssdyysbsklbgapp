package com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model

enum class CategorySource {
    DEFAULT,
    FIREBASE
}

data class JapaCategory(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val imageUrl: String? = null,
    val source: CategorySource,
    val isEnabled: Boolean = true,
    val sortOrder: Int = 0,
    val deepLinkKey: String? = null,
    /** Display / Room japa name — from Firebase `japaTitle` (or `japa_title`). */
    val japaTitle: String? = null,
    /** Room japa mantra — from Firebase `japaMantra` (or `japa_mantra`). */
    val japaMantra: String? = null,
    val japaTargetCount: Int = 1008
) {
    fun hasJapaTextConfig(): Boolean =
        !japaTitle.isNullOrBlank() && !japaMantra.isNullOrBlank()

    fun withRemoteOverlay(remote: JapaCategory): JapaCategory = copy(
        title = remote.title.ifBlank { title },
        subtitle = remote.subtitle ?: subtitle,
        imageUrl = remote.imageUrl ?: imageUrl,
        source = remote.source,
        isEnabled = remote.isEnabled,
        sortOrder = remote.sortOrder,
        deepLinkKey = remote.deepLinkKey ?: deepLinkKey,
        japaTitle = remote.japaTitle?.takeIf { it.isNotBlank() } ?: japaTitle,
        japaMantra = remote.japaMantra?.takeIf { it.isNotBlank() } ?: japaMantra,
        japaTargetCount = remote.japaTargetCount.takeIf { it > 0 } ?: japaTargetCount
    )
}