package com.example.app.data.firebase

import android.content.Context
import com.example.app.common.SharedPref
import com.example.app.data.models.firebase.FeedItem
import com.example.app.data.models.firebase.HomeBannerItem
import com.example.app.data.models.firebase.HomeConfig
import com.example.app.data.models.firebase.HomeMenuItem
import com.example.app.data.models.firebase.SideMenuItem
import com.example.app.utils.LogUtils
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class HomeConfigRepository(
    private val context: Context,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val gson: Gson = Gson()
) {

    suspend fun loadHomeConfig(forceRefresh: Boolean = false): HomeConfig = withContext(Dispatchers.IO) {
        if (!forceRefresh) {
            readCache()?.let { return@withContext it }
        }
        try {
            val doc = firestore.collection(COLLECTION_CONFIG).document(DOC_HOME).get().await()
            if (doc.exists()) {
                val json = gson.toJson(doc.data)
                val config = parseRootJson(json)
                writeCache(gson.toJson(config.toCacheJson()))
                return@withContext config
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
        readCache() ?: loadFromAssets()
    }

    private fun loadFromAssets(): HomeConfig {
        return try {
            val text = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            writeCache(text)
            parseRootJson(text)
        } catch (e: Exception) {
            LogUtils.logException(e)
            HomeConfig()
        }
    }

    private fun parseRootJson(raw: String): HomeConfig {
        val root = gson.fromJson(raw, JsonObject::class.java)

        val banners = parseList<HomeBannerItem>(
            root.getAsJsonObject("banners")?.getAsJsonArray("list")?.toString()
                ?: root.getAsJsonArray("banners")?.toString(),
            object : TypeToken<List<HomeBannerItem>>() {}.type
        ).sortedBy { it.order.toIntOrNull() ?: 0 }

        val menus = parseList<HomeMenuItem>(
            root.getAsJsonObject("menus")?.getAsJsonArray("list")?.toString()
                ?: root.getAsJsonArray("menus")?.toString(),
            object : TypeToken<List<HomeMenuItem>>() {}.type
        ).sortedBy { it.order.toIntOrNull() ?: 0 }
            .ensureJapaFirst()

        val feeds = parseList<FeedItem>(
            root.getAsJsonObject("feeds")?.getAsJsonArray("list")?.toString()
                ?: root.getAsJsonArray("feeds")?.toString(),
            object : TypeToken<List<FeedItem>>() {}.type
        )

        val sideMenu = parseList<SideMenuItem>(
            root.getAsJsonObject("sidemenu")?.getAsJsonArray("sidemenu")?.toString()
                ?: root.getAsJsonArray("sidemenu")?.toString(),
            object : TypeToken<List<SideMenuItem>>() {}.type
        ).sortedBy { it.order.toIntOrNull() ?: 0 }

        return HomeConfig(
            heroImageUrl = root.get("heroImageUrl")?.asString.orEmpty(),
            banners = banners,
            menus = menus,
            feeds = feeds,
            sideMenu = sideMenu
        )
    }

    private fun <T> parseList(json: String?, type: java.lang.reflect.Type): List<T> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            @Suppress("UNCHECKED_CAST")
            (gson.fromJson(json, type) as? List<T>) ?: emptyList()
        } catch (e: Exception) {
            LogUtils.logException(e)
            emptyList()
        }
    }

    private fun List<HomeMenuItem>.ensureJapaFirst(): List<HomeMenuItem> {
        if (isEmpty()) {
            return listOf(
                HomeMenuItem(
                    name = "JAPA",
                    code = "M0001",
                    linkurl = "ALL##REDIRECT##JAPA",
                    order = "1",
                    linktype = "1"
                )
            )
        }
        val japa = firstOrNull {
            it.name.equals("JAPA", true) || it.linkurl.contains("JAPA", true)
        }
        return if (japa == null) this else listOf(japa) + filterNot { it === japa }
    }

    private fun writeCache(json: String) {
        SharedPref.getInstance(context).addToStore(CACHE_KEY, json)
    }

    private fun readCache(): HomeConfig? {
        val cached = SharedPref.getInstance(context).getFromStore(CACHE_KEY)
        if (cached.isBlank()) return null
        return try {
            parseRootJson(cached)
        } catch (e: Exception) {
            LogUtils.logException(e)
            null
        }
    }

    private fun HomeConfig.toCacheJson(): Map<String, Any> = mapOf(
        "heroImageUrl" to heroImageUrl,
        "banners" to mapOf("list" to banners),
        "menus" to mapOf("list" to menus),
        "feeds" to mapOf("list" to feeds),
        "sidemenu" to mapOf("sidemenu" to sideMenu)
    )

    companion object {
        const val COLLECTION_CONFIG = "app_config"
        const val DOC_HOME = "home"
        const val ASSET_FILE = "offline_home_config.json"
        const val CACHE_KEY = "home_config_cache"
    }
}
