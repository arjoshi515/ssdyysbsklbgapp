package com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase

import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.FeedItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeBannerItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.HomeMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.InboxMessage
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.JapaCategoryConfigDefaults
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.JapaCategoryConfigItem
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.JapaDashboardPlacement
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.PopupBannerData
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.SideMenuItem
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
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

    suspend fun loadAppUpdateConfig(): com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.AppUpdateConfig =
        withContext(Dispatchers.IO) {
            val snap = database.reference.child("app_config").get().await()
            if (!snap.exists()) {
                return@withContext com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.AppUpdateConfig()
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
            com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.AppUpdateConfig(
                minVersionCode = minCode,
                forceUpdate = forceRaw.equals("T", true) || forceRaw.equals("true", true),
                title = snap.child("title").getValue(String::class.java).orEmpty(),
                description = snap.child("description").getValue(String::class.java).orEmpty(),
                buttonText = snap.child("buttontext").getValue(String::class.java).orEmpty(),
                skipButtonText = snap.child("skipbuttontext").getValue(String::class.java).orEmpty()
            )
        }

    suspend fun saveAppUpdateConfig(
        config: com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.AppUpdateConfig
    ) = withContext(Dispatchers.IO) {
        database.reference.child("app_config").updateChildren(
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

    suspend fun loadJapaCategories(): List<JapaCategoryConfigItem> = withContext(Dispatchers.IO) {
        val snap = database.reference.child("app_config").child("japa_categories").get().await()
        val remote: List<JapaCategoryConfigItem> = if (snap.exists()) {
            parseList(snap.value)
        } else {
            emptyList()
        }
        if (remote.isEmpty()) {
            return@withContext JapaCategoryConfigDefaults.categories()
        }
        mergeJapaCategoriesWithDefaults(remote)
    }

    suspend fun saveJapaCategories(list: List<JapaCategoryConfigItem>) = withContext(Dispatchers.IO) {
        val payload = list
            .filter { it.id.isNotBlank() }
            .sortedBy { it.sortOrder }
            .map { it.copy(source = "firebase").toFirebaseMap() }
        database.reference.child("app_config").child("japa_categories").setValue(payload).await()
    }

    suspend fun loadJapaDashboardPlacement(): JapaDashboardPlacement = withContext(Dispatchers.IO) {
        val snap = database.reference.child("home_common").child("japa_dashboard").get().await()
        if (!snap.exists()) return@withContext JapaDashboardPlacement()
        val showRaw = snap.child("show_on_home").value
        val showOnHome = when (showRaw) {
            is Boolean -> showRaw
            is Number -> showRaw.toInt() != 0
            is String -> showRaw.equals("T", true) || showRaw.equals("true", true) || showRaw == "1"
            else -> true
        }
        JapaDashboardPlacement(
            showOnHome = showOnHome,
            roles = snap.child("roles").getValue(String::class.java).orEmpty()
        )
    }

    suspend fun saveJapaDashboardPlacement(placement: JapaDashboardPlacement) = withContext(Dispatchers.IO) {
        database.reference.child("home_common").child("japa_dashboard").updateChildren(
            mapOf(
                "show_on_home" to if (placement.showOnHome) "T" else "F",
                "roles" to placement.roles.trim()
            )
        ).await()
        clearHomeCache()
    }

    private fun mergeJapaCategoriesWithDefaults(
        remote: List<JapaCategoryConfigItem>
    ): List<JapaCategoryConfigItem> {
        val defaults = JapaCategoryConfigDefaults.categories().associateBy { it.id }
        val remoteById = remote.associateBy { it.id }
        val order = LinkedHashSet<String>()
        defaults.keys.forEach { order.add(it) }
        remote.forEach { if (it.id.isNotBlank()) order.add(it.id) }
        return order.mapNotNull { id ->
            val base = defaults[id] ?: remoteById[id] ?: return@mapNotNull null
            val overlay = remoteById[id] ?: return@mapNotNull base
            overlay.copy(
                title = overlay.title.ifBlank { base.title },
                japaTitle = overlay.japaTitle.ifBlank { base.japaTitle },
                japaMantra = overlay.japaMantra.ifBlank { base.japaMantra },
                targetCount = if (overlay.targetCount > 0) overlay.targetCount else base.targetCount,
                deepLinkKey = overlay.deepLinkKey.ifBlank { base.deepLinkKey },
                sortOrder = if (overlay.sortOrder != 0) overlay.sortOrder else base.sortOrder
            )
        }
    }

    /**
     * Super Admin: enqueue a broadcast FCM job at `push_queue` for every app user.
     * - [sendNow] → `status=pending` + shared inbox `notifications/all` (fan-out to each uid)
     * - scheduled → `status=scheduled` + `scheduledAt` / `scheduledAtMillis` (inbox deferred for CF)
     * Live clients show a system-tray notification via [BroadcastNotificationWatcher]
     * when `notifications/all` is written. Console Messaging (topic
     * [Constants.FCM_TOPIC_ALL_USERS]) still delivers FCM when the app is killed.
     */
    suspend fun enqueuePush(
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
        val notifyId = NotificationInboxRepository.resolveNotifyId(notifyid)
            .ifBlank { NotificationInboxRepository.newNotifyId() }
        val resolvedType = type.trim().ifBlank {
            if (imagepath.isBlank()) "text" else "image"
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
            "targetUserId" to NotificationInboxRepository.BROADCAST_USER_ID,
            "targetTopic" to Constants.FCM_TOPIC_ALL_USERS,
            "fcmToken" to "",
            "status" to if (sendNow) "pending" else "scheduled",
            "scheduledAt" to scheduleLabel,
            "scheduledAtMillis" to (scheduleMs?.toString() ?: "")
        )
        database.reference.child("push_queue").push().setValue(payload).await()
        // Inbox only for send-now; scheduled delivery should write inbox when FCM is sent.
        if (sendNow) {
            val inbox = InboxMessage(
                id = notifyId,
                text = message,
                status = "1",
                transdate = SimpleDateFormat("M/d/yyyy h:mm:ss a", Locale.ENGLISH).format(Date()),
                title = title,
                deeplinkurl = linkurl,
                linktype = linktype.trim().ifBlank { "1" }
            )
            writeBroadcastInbox(inbox)
        }
    }

    /** Shared `notifications/all` plus a copy under every `users/{uid}` (no role filter). */
    private suspend fun writeBroadcastInbox(inbox: InboxMessage) {
        val map = NotificationInboxRepository.inboxMap(inbox)
        val notifyId = inbox.id
        val updates = hashMapOf<String, Any>(
            "${NotificationInboxRepository.PATH}/${NotificationInboxRepository.BROADCAST_USER_ID}/List/$notifyId" to map
        )
        try {
            val usersSnap = database.reference.child("users").get().await()
            usersSnap.children.forEach { child ->
                val uid = child.key ?: return@forEach
                if (uid.isNotBlank() && uid != NotificationInboxRepository.BROADCAST_USER_ID) {
                    updates["${NotificationInboxRepository.PATH}/$uid/List/$notifyId"] = map
                }
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
        database.reference.updateChildren(updates).await()
    }

    suspend fun loadBroadcastInbox(): List<InboxMessage> = withContext(Dispatchers.IO) {
        val snap = database.reference
            .child(NotificationInboxRepository.PATH)
            .child(NotificationInboxRepository.BROADCAST_USER_ID)
            .child("List")
            .get()
            .await()
        if (!snap.exists()) return@withContext emptyList()
        snap.children.mapNotNull { child ->
            val json = gson.toJson(child.value ?: return@mapNotNull null)
            val msg = gson.fromJson(json, InboxMessage::class.java) ?: return@mapNotNull null
            val id = msg.id.ifBlank { child.key.orEmpty() }
            if (id.isBlank()) null else msg.copy(id = id)
        }.sortedByDescending { it.transdate }
    }

    suspend fun upsertBroadcastInbox(message: InboxMessage) = withContext(Dispatchers.IO) {
        val id = NotificationInboxRepository.resolveNotifyId(message.id)
            .ifBlank { NotificationInboxRepository.newNotifyId() }
        val transdate = message.transdate.ifBlank {
            SimpleDateFormat("M/d/yyyy h:mm:ss a", Locale.ENGLISH).format(Date())
        }
        writeBroadcastInbox(
            message.copy(
                id = id,
                transdate = transdate,
                status = message.status.ifBlank { "1" },
                linktype = message.linktype.trim().ifBlank { "1" }
            )
        )
    }

    suspend fun deleteBroadcastInbox(id: String) = withContext(Dispatchers.IO) {
        val safeId = NotificationInboxRepository.sanitizeNotifyId(id)
        if (safeId.isBlank()) return@withContext
        val updates = hashMapOf<String, Any?>(
            "${NotificationInboxRepository.PATH}/${NotificationInboxRepository.BROADCAST_USER_ID}/List/$safeId" to null
        )
        try {
            val usersSnap = database.reference.child("users").get().await()
            usersSnap.children.forEach { child ->
                val uid = child.key ?: return@forEach
                if (uid.isNotBlank() && uid != NotificationInboxRepository.BROADCAST_USER_ID) {
                    updates["${NotificationInboxRepository.PATH}/$uid/List/$safeId"] = null
                }
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
        database.reference.updateChildren(updates).await()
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
