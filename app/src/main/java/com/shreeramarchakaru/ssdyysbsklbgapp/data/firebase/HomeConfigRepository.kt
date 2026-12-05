package com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase

import android.content.Context
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive
import com.google.gson.reflect.TypeToken
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeBannerItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeConfig
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.JapaDashboardPlacement
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.SideMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin.AdminSuggestFields
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Common home API (Realtime Database SDK): sections 1–3 + side menu under `home_common`.
 * Feeds / inbox / popup use separate repositories.
 */
class HomeConfigRepository(
    private val context: Context,
    private val database: FirebaseDatabase = Rtdb.instance,
    private val gson: Gson = Gson()
) {

    suspend fun loadHomeConfig(
        forceRefresh: Boolean = true,
        role: com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.UserRole? = null
    ): HomeConfig = withContext(Dispatchers.IO) {
        val resolvedRole = role ?: try {
            AuthRepository.getInstance(context).getCurrentAppUser().role
        } catch (_: Exception) {
            com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.UserRole.GUEST
        }
        try {
            LogUtils.logE("RTDB", "fetch ${Rtdb.DATABASE_URL}/$PATH_HOME_COMMON")
            val snapshot = database.reference.child(PATH_HOME_COMMON).get().await()
            if (snapshot.exists()) {
                val json = snapshotToJson(snapshot)
                LogUtils.logE("RTDB", "home_common ok bytes=${json.length}")
                val config = parseRootJson(json).forRole(resolvedRole)
                writeCache(gson.toJson(config.toCacheJson()))
                return@withContext config
            }
            LogUtils.logE("RTDB", "home_common missing")
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
        if (!forceRefresh) {
            readCache()?.forRole(resolvedRole)?.let {
                return@withContext it.withOfflineDefaults()
            }
        }
        (readCache() ?: loadFromAssets()).forRole(resolvedRole).withOfflineDefaults()
    }

    /** Guarantees JAPA + Bajane menus and About Us side item on cache/asset fallback. */
    private fun HomeConfig.withOfflineDefaults(): HomeConfig {
        var menus = menus.ensureJapaFirst()
        if (menus.none { it.name.equals("Bajane", true) || it.code.equals("M0004", true) }) {
            menus = menus + defaultBajaneMenuItem()
        }
        var side = sideMenu
        if (side.none {
                it.linkurl.contains("about_us", ignoreCase = true) ||
                    it.name.contains("About", ignoreCase = true)
            }
        ) {
            side = side + SideMenuItem(
                name = "About Us",
                code = "SM0005",
                linkurl = "ALL##REDIRECT##Details##about_us",
                order = "4",
                linktype = "1"
            )
        }
        if (side.none { isPrimaryJapaSideItem(it.linkurl, it.name) }) {
            side = listOf(
                SideMenuItem(
                    name = "JAPA",
                    code = "SM0001",
                    linkurl = "ALL##REDIRECT##JAPA",
                    order = "1",
                    linktype = "1"
                )
            ) + side
        }
        if (side.none { it.linkurl.uppercase().contains("JAPADASHBOARD") }) {
            side = side + defaultJapaDashboardSideItem()
        }
        return copy(menus = menus, sideMenu = side)
    }

    private fun HomeConfig.forRole(
        role: com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.UserRole
    ): HomeConfig {
        val placement = japaDashboard.copy(
            showOnHome = japaDashboard.showOnHome && rolesAllow(japaDashboard.roles, role)
        )
        return copy(
            banners = banners.filter { rolesAllow(it.roles, role) },
            menus = menus.filter { rolesAllow(it.roles, role) },
            sideMenu = sideMenu.filter { rolesAllow(it.roles, role) },
            japaDashboard = placement
        )
    }

    private fun snapshotToJson(snapshot: DataSnapshot): String {
        val value = snapshot.value ?: return "{}"
        return gson.toJson(value)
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
        val root = JsonParser.parseString(raw).asJsonObject

        val topBg = root.getAsJsonObject("top_bg")
        val hero = topBg?.get("imageurl")?.asString
            ?: root.get("heroImageUrl")?.asString.orEmpty()

        val bannersObj = root.getAsJsonObject("banners")
        val banners = parseList<HomeBannerItem>(
            bannersObj?.getAsJsonArray("list") ?: root.getAsJsonArray("banners")
        ).sortedBy { it.order.toIntOrNull() ?: 0 }

        val quick = root.getAsJsonObject("quickmenu") ?: root.getAsJsonObject("menus")
        val menus = parseList<HomeMenuItem>(
            quick?.getAsJsonArray("list") ?: root.getAsJsonArray("menus")
        ).sortedBy { it.order.toIntOrNull() ?: 0 }
            .ensureJapaFirst()

        val sideObj = root.getAsJsonObject("sidemenu")
        val sideMenu = parseList<SideMenuItem>(
            sideObj?.get("sidemenu")?.let { toJsonArray(it) }
                ?: root.getAsJsonArray("sidemenu")
        ).sortedBy { it.order.toIntOrNull() ?: 0 }

        val dashObj = root.getAsJsonObject("japa_dashboard")
        val japaDashboard = if (dashObj != null) {
            JapaDashboardPlacement(
                showOnHome = readJsonTf(dashObj.get("show_on_home"), defaultTrue = true),
                roles = jsonStringOrEmpty(dashObj.get("roles"))
            )
        } else {
            JapaDashboardPlacement(showOnHome = true)
        }

        return HomeConfig(
            heroImageUrl = hero.orEmpty(),
            banners = banners,
            menus = menus,
            sideMenu = sideMenu,
            japaDashboard = japaDashboard,
            statusCode = root.get("status_code")?.asString
                ?: bannersObj?.get("status_code")?.asString.orEmpty().ifBlank { "0" },
            statusDesc = root.get("status_desc")?.asString
                ?: bannersObj?.get("status_desc")?.asString.orEmpty().ifBlank { "success" }
        )
    }

    private fun toJsonArray(element: JsonElement): JsonArray? {
        return when {
            element.isJsonArray -> element.asJsonArray
            element.isJsonObject -> {
                val arr = JsonArray()
                element.asJsonObject.entrySet()
                    .sortedBy { it.key }
                    .forEach { arr.add(it.value) }
                arr
            }
            else -> null
        }
    }

    private inline fun <reified T> parseList(array: JsonArray?): List<T> {
        if (array == null) return emptyList()
        return try {
            val type = object : TypeToken<List<T>>() {}.type
            gson.fromJson<List<T>>(array, type) ?: emptyList()
        } catch (e: Exception) {
            LogUtils.logException(e)
            emptyList()
        }
    }

    private fun readJsonTf(element: JsonElement?, defaultTrue: Boolean): Boolean {
        if (element == null || element.isJsonNull) return defaultTrue
        if (element is JsonPrimitive) {
            return when {
                element.isBoolean -> element.asBoolean
                element.isNumber -> element.asInt != 0
                else -> AdminSuggestFields.storedTf(element.asString) == "T"
            }
        }
        return defaultTrue
    }

    private fun jsonStringOrEmpty(element: JsonElement?): String {
        if (element == null || element.isJsonNull) return ""
        if (element is JsonPrimitive && element.isString) return element.asString
        return element.toString()
    }

    private fun isPrimaryJapaSideItem(linkurl: String, name: String): Boolean {
        if (name.equals("JAPA", ignoreCase = true)) return true
        val u = linkurl.uppercase()
        return u.contains("REDIRECT##JAPA") &&
            !u.contains("JAPADASHBOARD") &&
            !u.contains("JAPATRACKER")
    }

    fun defaultJapaDashboardSideItem(): SideMenuItem = SideMenuItem(
        name = "Japa analytics",
        code = "SM0003",
        linkurl = "ALL##REDIRECT##JAPADASHBOARD",
        order = "2",
        linktype = "1"
    )

    private fun defaultJapaMenuItem(): HomeMenuItem = HomeMenuItem(
        name = "JAPA",
        code = "M0001",
        linkurl = "ALL##REDIRECT##JAPA",
        order = "1",
        linktype = "1"
    )

    private fun defaultBajaneMenuItem(): HomeMenuItem = HomeMenuItem(
        name = "Bajane",
        code = "M0004",
        imageurl = "https://drive.google.com/uc?export=view&id=1x0MIbnEF5jUHdattabZHrQYd1h6fcqAg",
        linkurl = "https://drive.google.com/file/d/1NeUGwiJM9tzFJS4Umuckd-HKHyNrV8sC/view?usp=sharing",
        order = "2",
        linktype = "4"
    )

    private fun List<HomeMenuItem>.ensureJapaFirst(): List<HomeMenuItem> {
        if (isEmpty()) {
            return listOf(defaultJapaMenuItem(), defaultBajaneMenuItem())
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
        "top_bg" to mapOf("imageurl" to heroImageUrl, "status_code" to statusCode, "status_desc" to statusDesc),
        "heroImageUrl" to heroImageUrl,
        "banners" to mapOf("list" to banners, "status_code" to statusCode, "status_desc" to statusDesc),
        "quickmenu" to mapOf("list" to menus, "status_code" to statusCode, "status_desc" to statusDesc),
        "sidemenu" to mapOf("sidemenu" to sideMenu, "status_code" to statusCode, "status_desc" to statusDesc),
        "japa_dashboard" to mapOf(
            "show_on_home" to if (japaDashboard.showOnHome) "T" else "F",
            "roles" to japaDashboard.roles
        )
    )

    companion object {
        const val PATH_HOME_COMMON = "home_common"
        const val ASSET_FILE = "offline_home_config.json"
        const val CACHE_KEY = "home_config_cache"
    }
}
