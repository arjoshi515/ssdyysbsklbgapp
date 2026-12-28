package com.shreeramarchakaru.ssdyysbsklbgapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.NotificationInboxRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.InboxMessage
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.content.ContentDetailsFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.content.ContentListFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.feeds.FeedDetailsFragment
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Central deep-link router.
 *
 * linktype:
 *   1 - in-app  -> ALL##REDIRECT##<PAGE>[##<KEY>]
 *       e.g. ALL##REDIRECT##Details##about_us
 *           ALL##REDIRECT##EvENTS##upcomming_events
 *   2 - WebView
 *   3 - external browser
 *   4 - PDF reader
 *   5 - YouTube / Instagram Reel in-app player
 */
object DeeplinkHandler {

    const val TYPE_IN_APP = "1"
    const val TYPE_WEBVIEW = "2"
    const val TYPE_EXTERNAL = "3"
    const val TYPE_PDF = "4"
    const val TYPE_VIDEO = "5"

    private val PUSH_EXTRA_KEYS = listOf(
        "notifytype", "notifyid", "id", "imagepath", "linkurl", "deeplinkurl",
        "linktype", "code", "type", "title", "message", "text",
        "google.message_id", "gcm.notification.title", "gcm.notification.body"
    )

    /**
     * Build push JSON from trampoline/`pushdata` string, or from individual FCM
     * data extras (system tray tap when app was backgrounded).
     */
    fun pushPayloadFromIntent(intent: Intent): JSONObject? {
        val raw = intent.getStringExtra("pushdata")
            ?: intent.getStringExtra("data")
        if (!raw.isNullOrBlank()) {
            return try {
                JSONObject(raw)
            } catch (e: Exception) {
                LogUtils.logException(e)
                null
            }
        }
        val hasAny = PUSH_EXTRA_KEYS.any { !intent.getStringExtra(it).isNullOrBlank() }
        if (!hasAny) return null
        return JSONObject().apply {
            PUSH_EXTRA_KEYS.forEach { key ->
                intent.getStringExtra(key)?.takeIf { it.isNotBlank() }?.let { put(key, it) }
            }
            if (optString("title").isBlank()) {
                optString("gcm.notification.title").takeIf { it.isNotBlank() }?.let { put("title", it) }
            }
            if (optString("message").isBlank()) {
                optString("gcm.notification.body").takeIf { it.isNotBlank() }?.let { put("message", it) }
            }
            val title = optString("title")
            val text = optString("message")
            val link = optString("linkurl").ifBlank { optString("deeplinkurl") }
            val stableId = NotificationInboxRepository.stableNotifyId(
                title,
                text,
                link,
                optString("notifyid"),
                optString("id"),
                optString("google.message_id")
            )
            if (stableId.isNotBlank()) {
                put("notifyid", stableId)
                put("id", stableId)
            }
            put("from_push", true)
        }
    }

    fun handle(activity: Activity, intent: Intent) {
        intent.getStringExtra(Constants.PROMOTECONTENT)?.let {
            processUri(activity, Uri.parse(it))
            return
        }
        val payload = pushPayloadFromIntent(intent) ?: return
        try {
            handle(activity as BaseActivity, payload)
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    fun handle(activity: BaseActivity, item: JSONObject) {
        if (isPushPayload(item)) {
            syncInboxFromPush(activity, item)
        }
        val linkUrl = item.optString("linkurl").ifEmpty {
            item.optString("deeplinkurl").ifEmpty { item.optString("url") }
        }
        val linkType = normalizeLinkType(item)
        val title = item.optString("title", item.optString("name"))
        route(activity, linkUrl, linkType, title, item)
    }

    /** Side-menu / banner JSON must not create inbox rows. */
    private fun isPushPayload(item: JSONObject): Boolean {
        if (item.optBoolean("from_push", false)) return true
        if (item.optString("from_push").equals("true", ignoreCase = true)) return true
        return item.optString("notifyid").isNotBlank() ||
            item.optString("id").isNotBlank() ||
            item.optString("google.message_id").isNotBlank()
    }

    /**
     * Tray / inbox / cold-start tap: upsert the same inbox row (never a new id)
     * and mark status=2. Covers background notification+data where FCM skipped
     * [AppFirebaseMessagingService].
     */
    private fun syncInboxFromPush(activity: BaseActivity, item: JSONObject) {
        val title = item.optString("title").ifBlank {
            item.optString("gcm.notification.title")
        }
        val text = item.optString("message").ifBlank {
            item.optString("text").ifBlank { item.optString("gcm.notification.body") }
        }
        val linkUrl = item.optString("linkurl").ifEmpty { item.optString("deeplinkurl") }
        val linkType = item.optString("linktype", TYPE_IN_APP)
        val id = NotificationInboxRepository.stableNotifyId(
            title,
            text,
            linkUrl,
            item.optString("notifyid"),
            item.optString("id"),
            item.optString("google.message_id")
        )
        if (id.isBlank() || (title.isBlank() && text.isBlank())) return
        activity.lifecycleScope.launch {
            try {
                NotificationInboxRepository(activity).upsertFromPush(
                    InboxMessage(
                        id = id,
                        text = text,
                        status = "2",
                        transdate = SimpleDateFormat(
                            "M/d/yyyy h:mm:ss a",
                            Locale.ENGLISH
                        ).format(Date()),
                        title = title,
                        deeplinkurl = linkUrl,
                        linktype = linkType
                    )
                )
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    /** RTDB / Gson may store linktype as number; [JSONObject.optString] would miss it. */
    private fun normalizeLinkType(item: JSONObject): String {
        if (!item.has("linktype") || item.isNull("linktype")) return TYPE_IN_APP
        val raw = item.opt("linktype")
        return when (raw) {
            null, JSONObject.NULL -> TYPE_IN_APP
            is Number -> raw.toInt().coerceIn(1, 5).toString()
            else -> raw.toString().trim().ifEmpty { TYPE_IN_APP }
        }
    }

    private fun route(
        activity: BaseActivity,
        linkUrl: String,
        linkType: String,
        title: String,
        item: JSONObject? = null
    ) {
        if (linkUrl.isEmpty()) return
        val resolvedType = linkType.trim().ifEmpty { TYPE_IN_APP }
        try {
            when (resolvedType) {
                TYPE_IN_APP -> routeInApp(activity, linkUrl, item)
                TYPE_WEBVIEW -> {
                    (activity as? HSVJMainActivity)?.openWebView(title, linkUrl)
                        ?: activity.launchExternalBrowser(linkUrl)
                }
                TYPE_EXTERNAL -> activity.launchExternalBrowser(linkUrl)
                TYPE_PDF -> {
                    (activity as? HSVJMainActivity)?.openPdf(title, linkUrl)
                        ?: activity.launchExternalBrowser(linkUrl)
                }
                TYPE_VIDEO -> {
                    (activity as? HSVJMainActivity)?.openVideoPlayer(title, linkUrl)
                        ?: activity.launchExternalBrowser(linkUrl)
                }
                else -> {
                    if (linkUrl.uppercase().contains("REDIRECT")) {
                        routeInApp(activity, linkUrl, item)
                    }
                }
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    private fun routeInApp(activity: BaseActivity, linkUrl: String, item: JSONObject?) {
        val parts = linkUrl.split("##")
        val page = if (linkUrl.lowercase().contains("redirect")) {
            parts.getOrElse(2) { linkUrl }
        } else {
            linkUrl
        }.trim()
        val main = activity as? HSVJMainActivity ?: return
        val japaRoute = com.shreeramarchakaru.ssdyysbsklbgapp.japa.navigation.JapaDeeplinkRouter
            .parseRedirect(linkUrl)
        if (japaRoute != null) {
            main.openJapaFromDeepLink(linkUrl)
            return
        }
        when (page.uppercase()) {
            "JAPA", "JAPAHOME" -> main.openJapaHome()
            "JAPATRACKER", "JAPATRACKERHOME" -> main.openJapaTracker()
            "JAPADASHBOARD", "JAPADASHBOARDHOME" -> {
                val placement = parts.getOrElse(3) { "" }.trim().uppercase()
                if (placement == "HOME") {
                    main.switchFragment(
                        HomeFragment.newInstance(scrollToJapaDashboard = true),
                        addToBackStack = false
                    )
                } else {
                    main.openJapaDashboard()
                }
            }
            "INBOX", "NOTIFICATIONS" -> main.openPushInbox()
            "HOME" -> main.switchFragment(HomeFragment(), addToBackStack = false)
            "FEEDDETAILS" -> {
                // Feed details already opened as bottom sheet from Home; keep for push payloads
                main.switchFragment(HomeFragment(), addToBackStack = true)
            }
            "NOTIFICATIONDETAILS" -> {
                LogUtils.logE("","item : $item" )
                item?.let { main.switchFragment(FeedDetailsFragment.newInstance(it)) }

            }
            "DETAILS" -> {
                val pageKey = parts.getOrElse(3) { "" }.trim()
                if (pageKey.isEmpty()) {
                    Toast.makeText(activity, R.string.content_load_failed, Toast.LENGTH_SHORT).show()
                    return
                }
                main.switchFragment(ContentDetailsFragment.newInstance(pageKey))
            }
            "EVENTS" -> {
                val pageKey = parts.getOrElse(3) { "" }.trim()
                if (pageKey.isEmpty()) {
                    Toast.makeText(activity, R.string.content_load_failed, Toast.LENGTH_SHORT).show()
                    return
                }
                main.switchFragment(ContentListFragment.newInstance(pageKey))
            }
            "LOGOUT" -> main.showLogoutPopUp()
            "ADMIN", "ADMINHUB" -> main.openAdmin()
            "STARTJAPA" -> {
                val fromBanner = item?.optBoolean("from_banner", false) == true ||
                    item?.optString("from_banner").equals("true", ignoreCase = true)
                val bannerId = item?.optString("banner_id").orEmpty()
                val consumeId = bannerId.ifBlank { item?.optString("imageurl").orEmpty() }
                main.openStartJapaFlow(
                    fromBanner = fromBanner,
                    bannerId = bannerId,
                    consumeId = consumeId
                )
            }
            else -> {
                LogUtils.logE("DeeplinkHandler", "Unknown in-app page: $page")
                Toast.makeText(activity, R.string.content_load_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun processUri(activity: Activity, uri: Uri?) {
        if (uri == null) return
        val linkUrl = uri.getQueryParameter("linkurl") ?: uri.toString()
        val linkType = uri.getQueryParameter("linktype") ?: TYPE_IN_APP
        val title = uri.getQueryParameter("title") ?: ""
        route(activity as BaseActivity, linkUrl, linkType, title)
    }
}
