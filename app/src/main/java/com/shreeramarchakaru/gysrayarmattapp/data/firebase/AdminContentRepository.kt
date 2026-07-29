package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.shreeramarchakaru.gysrayarmattapp.common.SharedPref
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.FeedItem
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.HomeBannerItem
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.HomeMenuItem
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.InboxMessage
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.PopupBannerData
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.SideMenuItem
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Super Admin / Admin writes to Console-friendly RTDB paths. */
class AdminContentRepository(
    private val database: FirebaseDatabase = Rtdb.instance,
    private val gson: Gson = Gson(),
    private val context: android.content.Context? = null
) {

    suspend fun saveHero(imageUrl: String, activationDate: String = "") = withContext(Dispatchers.IO) {
        database.reference.child("home_common").child("top_bg").setValue(
            mapOf(
                "top_bg" to "Banner",
                "imageurl" to imageUrl,
                "activationdate" to activationDate.ifBlank {
                    SimpleDateFormat("M/d/yyyy h:mm:ss a", Locale.ENGLISH).format(Date())
                },
                "status_code" to "0",
                "status_desc" to "success"
            )
        ).await()
        clearHomeCache()
    }

    suspend fun saveBanners(list: List<HomeBannerItem>) = withContext(Dispatchers.IO) {
        database.reference.child("home_common").child("banners").setValue(
            mapOf(
                "banner" to "Banner",
                "list" to toFirebaseList(list),
                "status_code" to "0",
                "status_desc" to "success"
            )
        ).await()
        clearHomeCache()
    }

    suspend fun loadBanners(): List<HomeBannerItem> = withContext(Dispatchers.IO) {
        val snap = database.reference.child("home_common").child("banners").child("list").get().await()
        parseList(snap.value)
    }

    suspend fun saveQuickMenu(list: List<HomeMenuItem>) = withContext(Dispatchers.IO) {
        database.reference.child("home_common").child("quickmenu").setValue(
            mapOf(
                "quickmenu" to "Quick Access",
                "list" to toFirebaseList(list),
                "status_code" to "0",
                "status_desc" to "success"
            )
        ).await()
        clearHomeCache()
    }

    suspend fun loadQuickMenu(): List<HomeMenuItem> = withContext(Dispatchers.IO) {
        val snap = database.reference.child("home_common").child("quickmenu").child("list").get().await()
        parseList(snap.value)
    }

    suspend fun saveSideMenu(list: List<SideMenuItem>) = withContext(Dispatchers.IO) {
        database.reference.child("home_common").child("sidemenu").setValue(
            mapOf(
                "sidemenu" to toFirebaseList(list),
                "status_code" to "0",
                "status_desc" to "success"
            )
        ).await()
        clearHomeCache()
    }

    suspend fun loadSideMenu(): List<SideMenuItem> = withContext(Dispatchers.IO) {
        val snap = database.reference.child("home_common").child("sidemenu").child("sidemenu").get().await()
        parseList(snap.value)
    }

    suspend fun savePopup(roleid: String, data: PopupBannerData) = withContext(Dispatchers.IO) {
        database.reference.child("popup_banner").child(roleid).setValue(
            mapOf(
                "data" to toFirebaseMap(data),
                "status_code" to "0",
                "status_desc" to "success"
            )
        ).await()
    }

    suspend fun loadPopup(roleid: String): PopupBannerData = withContext(Dispatchers.IO) {
        val snap = database.reference.child("popup_banner").child(roleid).child("data").get().await()
        if (!snap.exists()) return@withContext PopupBannerData()
        gson.fromJson(gson.toJson(snap.value), PopupBannerData::class.java) ?: PopupBannerData()
    }

    suspend fun loadFeeds(roleid: String): List<FeedItem> = withContext(Dispatchers.IO) {
        val snap = database.reference.child("feeds").child(roleid).child("list").get().await()
        parseList(snap.value)
    }

    suspend fun saveFeeds(roleid: String, feedname: String, list: List<FeedItem>) =
        withContext(Dispatchers.IO) {
            database.reference.child("feeds").child(roleid).setValue(
                mapOf(
                    "feedname" to feedname,
                    "count" to list.size,
                    "list" to toFirebaseList(list),
                    "status_code" to "0",
                    "status_desc" to "Success"
                )
            ).await()
            context?.let {
                SharedPref.getInstance(it).removeValue(FeedRepository.CACHE_KEY)
            }
        }

    suspend fun loadAppUpdateConfig(): com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.AppUpdateConfig =
        withContext(Dispatchers.IO) {
            val snap = database.reference.child("app_config").get().await()
            if (!snap.exists()) {
                return@withContext com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.AppUpdateConfig()
            }
            val minCode = when (val v = snap.child("min_version_code").value) {
                is Number -> v.toLong()
                is String -> v.trim().toLongOrNull() ?: 1L
                else -> 1L
            }
            val forceRaw = when (val v = snap.child("force_update").value) {
                is Boolean -> if (v) "T" else "F"
                is Number -> if (v.toInt() != 0) "T" else "F"
                is String -> v
                else -> "F"
            }
            com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.AppUpdateConfig(
                minVersionCode = minCode,
                forceUpdate = forceRaw.equals("T", true) || forceRaw.equals("true", true),
                title = snap.child("title").getValue(String::class.java).orEmpty(),
                description = snap.child("description").getValue(String::class.java).orEmpty(),
                buttonText = snap.child("buttontext").getValue(String::class.java).orEmpty(),
                skipButtonText = snap.child("skipbuttontext").getValue(String::class.java).orEmpty()
            )
        }

    suspend fun saveAppUpdateConfig(
        config: com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.AppUpdateConfig
    ) = withContext(Dispatchers.IO) {
        database.reference.child("app_config").setValue(
            mapOf(
                "min_version_code" to config.minVersionCode,
                "force_update" to if (config.forceUpdate) "T" else "F",
                "title" to config.title,
                "description" to config.description,
                "buttontext" to config.buttonText,
                "skipbuttontext" to config.skipButtonText
            )
        ).await()
    }

    suspend fun enqueuePush(
        targetUserId: String,
        title: String,
        message: String,
        linkurl: String,
        linktype: String,
        imagepath: String = ""
    ) = withContext(Dispatchers.IO) {
        val notifyId = System.currentTimeMillis().toString()
        val payload = mapOf(
            "notifytype" to "update",
            "notifyid" to notifyId,
            "imagepath" to imagepath,
            "linkurl" to linkurl,
            "linktype" to linktype,
            "code" to "adminconfig",
            "type" to if (imagepath.isBlank()) "text" else "image",
            "title" to title,
            "message" to message,
            "targetUserId" to targetUserId,
            "status" to "pending"
        )
        database.reference.child("push_queue").push().setValue(payload).await()
        if (targetUserId.isNotBlank()) {
            val inbox = InboxMessage(
                id = notifyId,
                text = message,
                status = "1",
                transdate = SimpleDateFormat("M/d/yyyy h:mm:ss a", Locale.ENGLISH).format(Date()),
                title = title,
                deeplinkurl = linkurl,
                linktype = linktype
            )
            database.reference.child("notifications").child(targetUserId)
                .child("List").child(notifyId).setValue(toFirebaseMap(inbox)).await()
        }
    }

    /** RTDB rejects Kotlin data-class POJOs inconsistently; write plain maps. */
    private fun <T> toFirebaseList(list: List<T>): List<Map<String, Any?>> {
        val json = gson.toJson(list)
        val type = object : TypeToken<List<Map<String, Any?>>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    private fun <T> toFirebaseMap(value: T): Map<String, Any?> {
        val json = gson.toJson(value)
        val type = object : TypeToken<Map<String, Any?>>() {}.type
        return gson.fromJson(json, type) ?: emptyMap()
    }

    private fun clearHomeCache() {
        context?.let {
            SharedPref.getInstance(it).removeValue(HomeConfigRepository.CACHE_KEY)
        }
    }

    private inline fun <reified T> parseList(value: Any?): List<T> {
        if (value == null) return emptyList()
        return try {
            val json = gson.toJson(value)
            val type = object : TypeToken<List<T>>() {}.type
            if (json.trimStart().startsWith("{")) {
                val mapType = object : TypeToken<Map<String, T>>() {}.type
                val map: Map<String, T> = gson.fromJson(json, mapType) ?: emptyMap()
                map.entries.sortedBy { it.key }.map { it.value }
            } else {
                gson.fromJson(json, type) ?: emptyList()
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
            emptyList()
        }
    }
}
