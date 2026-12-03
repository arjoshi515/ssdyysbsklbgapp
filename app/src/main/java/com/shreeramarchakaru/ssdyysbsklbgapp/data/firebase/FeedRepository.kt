package com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase

import android.content.Context
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.FeedItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.FeedListResponse
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** Separate Feed List API — RTDB path `feeds/{roleid}`. */
class FeedRepository(
    private val context: Context,
    private val database: FirebaseDatabase = Rtdb.instance,
    private val gson: Gson = Gson()
) {

    suspend fun loadFeeds(
        userid: String = UserIdentity.userId(context),
        roleid: String = UserIdentity.roleId(context),
        forceRefresh: Boolean = true
    ): FeedListResponse = withContext(Dispatchers.IO) {
        val role = try {
            AuthRepository.getInstance(context).getCurrentAppUser().role
        } catch (_: Exception) {
            com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.UserRole.GUEST
        }
        try {
            LogUtils.logE("RTDB", "fetch feeds/$roleid")
            val snap = database.reference.child(PATH_FEEDS).child(roleid).get().await()
            if (snap.exists()) {
                val response = parse(snapshotToJson(snap)).forRole(role)
                writeCache(gson.toJson(response))
                return@withContext response
            }
            val all = database.reference.child(PATH_FEEDS).get().await()
            if (all.exists() && all.hasChild("list")) {
                val response = parse(snapshotToJson(all)).forRole(role)
                writeCache(gson.toJson(response))
                return@withContext response
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
        (readCache() ?: loadFromAssets()).forRole(role)
    }

    private fun FeedListResponse.forRole(
        role: com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.UserRole
    ): FeedListResponse {
        val filtered = list.filter { rolesAllow(it.roles, role) }
        return copy(list = filtered, count = filtered.size)
    }

    private fun snapshotToJson(snapshot: DataSnapshot): String =
        gson.toJson(snapshot.value ?: emptyMap<String, Any>())

    private fun loadFromAssets(): FeedListResponse {
        return try {
            val text = context.assets.open(HomeConfigRepository.ASSET_FILE).bufferedReader().use { it.readText() }
            val root = JsonParser.parseString(text).asJsonObject
            val feeds = root.getAsJsonObject("feeds") ?: return FeedListResponse()
            parse(feeds.toString())
        } catch (e: Exception) {
            LogUtils.logException(e)
            FeedListResponse()
        }
    }

    private fun parse(raw: String): FeedListResponse {
        val root = JsonParser.parseString(raw).asJsonObject
        val list = parseList<FeedItem>(toJsonArray(root.get("list")))
        return FeedListResponse(
            feedname = root.get("feedname")?.asString.orEmpty(),
            count = root.get("count")?.asInt ?: list.size,
            list = list,
            status_code = root.get("status_code")?.asString ?: "0",
            status_desc = root.get("status_desc")?.asString ?: "Success"
        )
    }

    private fun toJsonArray(element: JsonElement?): JsonArray? {
        if (element == null || element.isJsonNull) return null
        if (element.isJsonArray) return element.asJsonArray
        if (element.isJsonObject) {
            val arr = JsonArray()
            element.asJsonObject.entrySet().sortedBy { it.key }.forEach { arr.add(it.value) }
            return arr
        }
        return null
    }

    private inline fun <reified T> parseList(array: JsonArray?): List<T> {
        if (array == null) return emptyList()
        return try {
            gson.fromJson(array, object : TypeToken<List<T>>() {}.type) ?: emptyList()
        } catch (e: Exception) {
            LogUtils.logException(e)
            emptyList()
        }
    }

    private fun writeCache(json: String) {
        SharedPref.getInstance(context).addToStore(CACHE_KEY, json)
    }

    private fun readCache(): FeedListResponse? {
        val cached = SharedPref.getInstance(context).getFromStore(CACHE_KEY)
        if (cached.isBlank()) return null
        return try {
            parse(cached)
        } catch (e: Exception) {
            LogUtils.logException(e)
            null
        }
    }

    companion object {
        const val PATH_FEEDS = "feeds"
        const val CACHE_KEY = "feeds_cache"
    }
}
