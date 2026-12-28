package com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.JapaCategoryIds
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.CategorySource
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaCategory
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.remote.JapaCategoryRemoteSource
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaModuleRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class JapaCategoryRepository(context: Context) {

    private val remote = JapaCategoryRemoteSource(context.applicationContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _categories = MutableLiveData<List<JapaCategory>>(defaultCategories())
    val categories: LiveData<List<JapaCategory>> = _categories

    init {
        refresh()
    }

    fun refresh() {
        val base = defaultCategories().associateBy { it.id }.toMutableMap()
        scope.launch {
            val fromAssets = remote.loadAssetDefaults()
            for (c in fromAssets) {
                if (c.id.isNotBlank()) base[c.id] = c
            }
            val remoteOnly = remote.fetchRemoteOverrides()
            for (c in remoteOnly) {
                if (c.id.isBlank() || !c.isEnabled) continue
                val existing = base[c.id]
                base[c.id] = when {
                    existing != null -> existing.withRemoteOverlay(c)
                    c.source == CategorySource.FIREBASE -> c
                    else -> c
                }
            }
            val merged = base.values
                .filter { it.isEnabled }
                .sortedBy { it.sortOrder }
            _categories.postValue(merged)
            syncJapaTextFromCategories(merged)
        }
    }

    private suspend fun syncJapaTextFromCategories(categories: List<JapaCategory>) {
        val data = JapaModuleRegistry.dataSource ?: return
        categories.filter { it.hasJapaTextConfig() }.forEach { category ->
            data.syncCategoryJapaFromConfig(category)
        }
    }

    fun categoryForDeepLinkKey(key: String): JapaCategory? {
        val normalized = key.trim().uppercase()
        return _categories.value?.firstOrNull {
            it.deepLinkKey?.uppercase() == normalized
        } ?: when (normalized) {
            "SHRISURYANRAYAN", "SHRISURYANARAYAN" -> defaultCategories().first()
            "KRISHNA" -> baseFallback().find { it.id == JapaCategoryIds.KRISHNA }
            else -> null
        }
    }

    fun categoryById(id: String): JapaCategory? =
        _categories.value?.firstOrNull { it.id == id }
            ?: baseFallback().find { it.id == id }

    companion object {
        fun defaultCategories(): List<JapaCategory> = listOf(
            JapaCategory(
                id = JapaCategoryIds.SHRI_SURYANARAYAN,
                title = "Shri Suryanarayan Nama Japa",
                source = CategorySource.DEFAULT,
                isEnabled = true,
                sortOrder = 1,
                deepLinkKey = "SHRISURYANRAYAN"
            ),
            JapaCategory(
                id = JapaCategoryIds.CUSTOM,
                title = "Custom Japa",
                source = CategorySource.DEFAULT,
                isEnabled = true,
                sortOrder = 2
            )
        )

        private fun baseFallback(): List<JapaCategory> =
            defaultCategories() + JapaCategory(
                id = JapaCategoryIds.KRISHNA,
                title = "Krishna Japa",
                source = CategorySource.FIREBASE,
                isEnabled = true,
                sortOrder = 3,
                deepLinkKey = "KRISHNA"
            )
    }
}