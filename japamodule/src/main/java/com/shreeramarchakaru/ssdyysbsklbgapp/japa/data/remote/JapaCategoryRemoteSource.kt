package com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.remote

import android.content.Context
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.CategorySource
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaCategory
import kotlinx.coroutines.tasks.await
import java.io.BufferedReader

class JapaCategoryRemoteSource(private val context: Context) {

    private val gson = Gson()

    fun loadAssetDefaults(): List<JapaCategory> =
        readAssetJson()?.japaCategories?.map { it.toModel(CategorySource.DEFAULT) }.orEmpty()

    suspend fun fetchRemoteOverrides(): List<JapaCategory> {
        return try {
            val snap = FirebaseDatabase.getInstance()
                .reference
                .child("app_config")
                .child("japa_categories")
                .get()
                .await()
            if (!snap.exists()) return emptyList()
            parseCategoriesJson(snap.value)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseCategoriesJson(raw: Any?): List<JapaCategory> {
        if (raw == null) return emptyList()
        val json = gson.toJson(raw)
        return when (raw) {
            is List<*> -> {
                val type = object : TypeToken<List<RemoteCategory>>() {}.type
                gson.fromJson<List<RemoteCategory>>(json, type)
            }
            is Map<*, *> -> {
                if (raw.containsKey("japa_categories")) {
                    gson.fromJson(json, RemoteEnvelope::class.java)?.japaCategories
                } else {
                    gson.fromJson(json, RemoteCategory::class.java)?.let { listOf(it) }
                }
            }
            else -> emptyList()
        }?.map { it.toModel(CategorySource.FIREBASE) }.orEmpty()
    }

    private fun readAssetJson(): RemoteEnvelope? {
        return try {
            context.assets.open(ASSET_FILE).bufferedReader().use(BufferedReader::readText).let {
                gson.fromJson(it, RemoteEnvelope::class.java)
            }
        } catch (_: Exception) {
            null
        }
    }

    private data class RemoteEnvelope(
        @SerializedName("japa_categories") val japaCategories: List<RemoteCategory> = emptyList()
    )

    private data class RemoteCategory(
        val id: String = "",
        val title: String = "",
        val subtitle: String? = null,
        @SerializedName("imageUrl") val imageUrl: String? = null,
        val source: String? = null,
        @SerializedName("isEnabled") val isEnabled: Boolean = true,
        @SerializedName("sortOrder") val sortOrder: Int = 0,
        @SerializedName("deepLinkKey") val deepLinkKey: String? = null,
        @SerializedName("japaTitle") val japaTitle: String? = null,
        @SerializedName("japa_title") val japaTitleSnake: String? = null,
        @SerializedName("japaMantra") val japaMantra: String? = null,
        @SerializedName("japa_mantra") val japaMantraSnake: String? = null,
        @SerializedName("targetCount") val targetCount: Int = 0,
        @SerializedName("japaTargetCount") val japaTargetCount: Int = 0
    ) {
        fun toModel(fallbackSource: CategorySource): JapaCategory {
            val resolvedSource = when (source?.lowercase()) {
                "firebase" -> CategorySource.FIREBASE
                "default" -> CategorySource.DEFAULT
                else -> fallbackSource
            }
            val resolvedTitle = japaTitle?.trim()?.takeIf { it.isNotEmpty() }
                ?: japaTitleSnake?.trim()?.takeIf { it.isNotEmpty() }
            val resolvedMantra = japaMantra?.trim()?.takeIf { it.isNotEmpty() }
                ?: japaMantraSnake?.trim()?.takeIf { it.isNotEmpty() }
            val resolvedTarget = when {
                japaTargetCount > 0 -> japaTargetCount
                targetCount > 0 -> targetCount
                else -> 1008
            }
            return JapaCategory(
                id = id.trim(),
                title = title.trim(),
                subtitle = subtitle?.trim()?.takeIf { it.isNotEmpty() },
                imageUrl = imageUrl?.trim()?.takeIf { it.isNotEmpty() },
                source = resolvedSource,
                isEnabled = isEnabled,
                sortOrder = sortOrder,
                deepLinkKey = deepLinkKey?.trim()?.takeIf { it.isNotEmpty() },
                japaTitle = resolvedTitle,
                japaMantra = resolvedMantra,
                japaTargetCount = resolvedTarget
            )
        }
    }

    companion object {
        private const val ASSET_FILE = "japa_categories_default.json"
    }
}