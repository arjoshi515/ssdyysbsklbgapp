package com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model

import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.JapaCategoryIds

data class JapaItem(
    val id: Long = 0,
    val name: String,
    val mantra: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val imageUrl: String? = null,
    val localImagePath: String? = null,
    val isCompleted: Boolean = false,
    val isStarted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val startJapaId: String = "",
    val categoryId: String = JapaCategoryIds.SHRI_SURYANARAYAN
) {
    val isJapaTracked: Boolean
        get() = startJapaId.isNotBlank()
}

data class JapaSessionItem(
    val id: Long = 0,
    val japaId: Long,
    val sessionCount: Int,
    val startTime: Long,
    val endTime: Long? = null,
    val isCompleted: Boolean = false,
    val remarks: String? = null
)