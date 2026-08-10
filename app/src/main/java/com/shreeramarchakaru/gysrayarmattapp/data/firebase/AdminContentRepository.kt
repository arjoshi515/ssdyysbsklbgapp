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

    suspend fun loadEvents(): List<FeedItem> = withContext(Dispatchers.IO) {
        val snap = database.reference.child(EVENTS_PATH).child("list").get().await()
        parseList(snap.value)
    }

    suspend fun saveEvents(feedname: String, list: List<FeedItem>) = withContext(Dispatchers.IO) {
        database.reference.child(EVENTS_PATH).setValue(
            mapOf(
                "feedname" to feedname.ifBlank { "Upcoming Events" },
                "count" to list.size,
                "list" to toFirebaseList(list),
                "status_code" to "0",
                "status_desc" to "Success"
            )
        ).await()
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

    /**
     * Super Admin: enqueue FCM job at `push_queue`.
     * - [sendNow] → `status=pending` + immediate inbox row
     * - scheduled → `status=scheduled` + `scheduledAt` / `scheduledAtMillis` (inbox deferred for CF)
     * Delivery still requires Console Messaging or a Cloud Function draining the queue.
     */
    suspend fun enqueuePush(
        targetUserId: String,
        title: String,
        message: String,
        linkurl: String,
        linktype: String,
        imagepath: String = "",
        notifytype: String = "update",
        notifyid: String = "",
        code: String = "adminconfig",
        type: String = "",
        sendNow: Boolean = true,
        scheduledAtMillis: Long? = null
    ) = withContext(Dispatchers.IO) {
        val notifyId = notifyid.trim().ifBlank { System.currentTimeMillis().toString() }
        val resolvedType = type.trim().ifBlank {
            if (imagepath.isBlank()) "text" else "image"
        }
        var fcmToken = ""
        if (targetUserId.isNotBlank()) {
            fcmToken = database.reference.child("users").child(targetUserId)
                .child("fcmToken").get().await().getValue(String::class.java).orEmpty()
        }
        val scheduleMs = if (sendNow) null else scheduledAtMillis
        val scheduleLabel = scheduleMs?.let {
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.ENGLISH).format(Date(it))
        }.orEmpty()
        val payload = mapOf(
            "notifytype" to notifytype.trim().ifBlank { "update" },
            "notifyid" to notifyId,
            "imagepath" to imagepath,
            "linkurl" to linkurl,
            "linktype" to linktype.trim().ifBlank { "1" },
            "code" to code.trim().ifBlank { "adminconfig" },
            "type" to resolvedType,
            "title" to title,
            "message" to message,
            "targetUserId" to targetUserId,
            "fcmToken" to fcmToken,
            "status" to if (sendNow) "pending" else "scheduled",
            "scheduledAt" to scheduleLabel,
            "scheduledAtMillis" to (scheduleMs?.toString() ?: "")
        )
        database.reference.child("push_queue").push().setValue(payload).await()
        // Inbox only for send-now; scheduled delivery should write inbox when FCM is sent.
        if (sendNow && targetUserId.isNotBlank()) {
            val inbox = InboxMessage(
                id = notifyId,
                text = message,
                status = "1",
                transdate = SimpleDateFormat("M/d/yyyy h:mm:ss a", Locale.ENGLISH).format(Date()),
                title = title,
                deeplinkurl = linkurl,
                linktype = linktype.trim().ifBlank { "1" }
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

    companion object {
        const val EVENTS_PATH = "upcomming_events"
    }
}
