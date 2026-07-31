package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.FeedItem
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.FeedListResponse
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.StaticPageContent
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Loads top-level RTDB content nodes (same placement style as `app_config`).
 * Single-object pages via Details: `about_us`, `privacy_policy`.
 * List pages via EvENTS: e.g. `upcomming_events`.
 */
class StaticPageRepository(
    private val database: FirebaseDatabase = Rtdb.instance,
    private val gson: Gson = Gson()
) {

    suspend fun loadPage(pageKey: String): StaticPageContent? = withContext(Dispatchers.IO) {
        try {
            if (pageKey.isBlank()) return@withContext null
            val snap = database.reference.child(pageKey).get().await()
            if (!snap.exists()) return@withContext null
            StaticPageContent(
                imgurl = snap.child("imgurl").getValue(String::class.java).orEmpty(),
                desc = snap.child("desc").getValue(String::class.java).orEmpty(),
                title = snap.child("title").getValue(String::class.java).orEmpty()
            )
        } catch (e: Exception) {
            LogUtils.logException(e)
            null
        }
    }

    /** List-shaped node; missing/failed load returns an empty [FeedListResponse]. */
    suspend fun loadListPage(pageKey: String): FeedListResponse = withContext(Dispatchers.IO) {
        try {
            if (pageKey.isBlank()) return@withContext FeedListResponse()
            val snap = database.reference.child(pageKey).get().await()
            if (!snap.exists()) return@withContext FeedListResponse()
            parseFeedList(gson.toJson(snap.value ?: emptyMap<String, Any>()))
        } catch (e: Exception) {
            LogUtils.logException(e)
            FeedListResponse()
        }
    }

    private fun parseFeedList(raw: String): FeedListResponse {
        val root = JsonParser.parseString(raw).asJsonObject
        val list = parseFeedItems(toJsonArray(root.get("list")))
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

    private fun parseFeedItems(array: JsonArray?): List<FeedItem> {
        if (array == null) return emptyList()
        return try {
            array.mapNotNull { el ->
                if (!el.isJsonObject) return@mapNotNull null
                val obj = el.asJsonObject
                val idEl = obj.get("id")
                val id = when {
                    idEl == null || idEl.isJsonNull -> 0L
                    idEl.isJsonPrimitive && idEl.asJsonPrimitive.isNumber -> idEl.asLong
                    else -> idEl.asString.toLongOrNull() ?: 0L
                }
                FeedItem(
                    id = id,
                    title = obj.get("title")?.asString.orEmpty(),
                    dsec = obj.get("dsec")?.asString.orEmpty(),
                    summery = obj.get("summery")?.asString.orEmpty(),
                    imgurl = obj.get("imgurl")?.asString.orEmpty(),
                    linkurl = obj.get("linkurl")?.asString.orEmpty(),
                    linktype = obj.get("linktype")?.asString ?: "1",
                    roles = obj.get("roles")?.asString.orEmpty()
                )
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
            emptyList()
        }
    }
}
