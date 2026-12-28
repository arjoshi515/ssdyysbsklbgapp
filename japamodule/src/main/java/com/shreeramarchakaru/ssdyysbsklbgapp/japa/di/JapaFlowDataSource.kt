package com.shreeramarchakaru.ssdyysbsklbgapp.japa.di

import androidx.lifecycle.LiveData
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaCategory
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaSessionItem

interface JapaFlowDataSource {
    fun observeAllJapas(): LiveData<List<JapaItem>>
    fun observeJapasByCategory(categoryId: String): LiveData<List<JapaItem>>
    suspend fun getJapaById(japaId: Long): JapaItem?
    suspend fun addJapa(japa: JapaItem): Long
    suspend fun updateJapa(japa: JapaItem)
    suspend fun updateJapaCount(japaId: Long, count: Int)
    suspend fun markJapaAsStarted(japaId: Long)
    suspend fun markJapaAsCompleted(japaId: Long)
    suspend fun startJapaSession(japaId: Long): Long
    suspend fun updateJapaSession(session: JapaSessionItem)
    suspend fun getActiveSession(): JapaSessionItem?
    suspend fun getJapaIncrement(): Int
    suspend fun setJapaIncrement(increment: Int)
    fun isBannerConsumed(bannerId: String): Boolean

    /** Applies Firebase (or asset) japa title/mantra to Room for this category. */
    suspend fun syncCategoryJapaFromConfig(category: JapaCategory)
}