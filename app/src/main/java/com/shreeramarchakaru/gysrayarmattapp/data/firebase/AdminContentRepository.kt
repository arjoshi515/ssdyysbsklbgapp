package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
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
    private val gson: Gson = Gson()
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
    }

    suspend fun saveBanners(list: List<HomeBannerItem>) = withContext(Dispatchers.IO) {
        database.reference.child("home_common").child("banners").setValue(
            mapOf(
                "banner" to "Banner",
                "list" to list,
                "status_code" to "0",
                "status_desc" to "success"
            )
        ).await()
    }

    suspend fun loadBanners(): List<HomeBannerItem> = withContext(Dispatchers.IO) {
        val snap = database.reference.child("home_common").child("banners").child("list").get().await()
        parseList(snap.value)
    }

    suspend fun saveQuickMenu(list: List<HomeMenuItem>) = withContext(Dispatchers.IO) {
        database.reference.child("home_common").child("quickmenu").setValue(
            mapOf(
                "quickmenu" to "Quick Access",
                "list" to list,
                "status_code" to "0",
                "status_desc" to "success"
            )
        ).await()
    }

    suspend fun loadQuickMenu(): List<HomeMenuItem> = withContext(Dispatchers.IO) {
        val snap = database.reference.child("home_common").child("quickmenu").child("list").get().await()
        parseList(snap.value)
    }

    suspend fun saveSideMenu(list: List<SideMenuItem>) = withContext(Dispatchers.IO) {
        database.reference.child("home_common").child("sidemenu").setValue(
            mapOf(
                "sidemenu" to list,
                "status_code" to "0",
                "status_desc" to "success"
            )
        ).await()
    }

    suspend fun loadSideMenu(): List<SideMenuItem> = withContext(Dispatchers.IO) {
        val snap = database.reference.child("home_common").child("sidemenu").child("sidemenu").get().await()
        parseList(snap.value)
    }

    suspend fun savePopup(roleid: String, data: PopupBannerData) = withContext(Dispatchers.IO) {
        database.reference.child("popup_banner").child(roleid).setValue(
            mapOf(
                "data" to data,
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
                    "list" to list,
                    "status_code" to "0",
                    "status_desc" to "Success"
                )
            ).await()
        }

    /**
     * Queue FCM job for Console / Function + write inbox for target user.
     */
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
                .child("List").child(notifyId).setValue(inbox).await()
        }
    }

    private inline fun <reified T> parseList(value: Any?): List<T> {
        if (value == null) return emptyList()
        return try {
            val json = gson.toJson(value)
            val type = object : com.google.gson.reflect.TypeToken<List<T>>() {}.type
            // RTDB may return map
            if (json.trimStart().startsWith("{")) {
                val mapType = object : com.google.gson.reflect.TypeToken<Map<String, T>>() {}.type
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
