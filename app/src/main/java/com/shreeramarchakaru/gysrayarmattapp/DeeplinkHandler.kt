package com.shreeramarchakaru.gysrayarmattapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.shreeramarchakaru.gysrayarmattapp.constants.Constants
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.NotificationInboxRepository
import com.shreeramarchakaru.gysrayarmattapp.ui.content.ContentDetailsFragment
import com.shreeramarchakaru.gysrayarmattapp.ui.content.ContentListFragment
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.launch
import org.json.JSONObject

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
 */
object DeeplinkHandler {

    const val TYPE_IN_APP = "1"
    const val TYPE_WEBVIEW = "2"
    const val TYPE_EXTERNAL = "3"
    const val TYPE_PDF = "4"

    fun handle(activity: Activity, intent: Intent) {
        intent.getStringExtra(Constants.PROMOTECONTENT)?.let {
            processUri(activity, Uri.parse(it))
            return
        }
        val pushData = intent.getStringExtra("pushdata") ?: return
        try {
            handle(activity as BaseActivity, JSONObject(pushData))
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    fun handle(activity: BaseActivity, item: JSONObject) {
        markInboxReadFromPush(activity, item)
        val linkUrl = item.optString("linkurl").ifEmpty {
            item.optString("deeplinkurl").ifEmpty { item.optString("url") }
        }
        val linkType = item.optString("linktype", TYPE_IN_APP)
        val title = item.optString("title", item.optString("name"))
        route(activity, linkUrl, linkType, title, item)
    }

    /** Tray tap / deep link with notifyid → mark inbox row status=2. */
    private fun markInboxReadFromPush(activity: BaseActivity, item: JSONObject) {
        val id = item.optString("notifyid").ifBlank { item.optString("id") }
        if (id.isBlank()) return
        activity.lifecycleScope.launch {
            try {
                NotificationInboxRepository(activity).markRead(id, status = "2")
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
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
        try {
            when (linkType) {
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
                else -> {}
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
        }
        val main = activity as? HSVJMainActivity ?: return
        when (page.uppercase()) {
            "JAPA", "JAPAHOME" -> main.openJapaHome()
            "JAPATRACKER", "JAPATRACKERHOME" -> main.openJapaTracker()
            "INBOX", "NOTIFICATIONS" -> main.openPushInbox()
            "HOME" -> main.switchFragment(HomeFragment(), addToBackStack = false)
            "FEEDDETAILS" -> {
                // Feed details already opened as bottom sheet from Home; keep for push payloads
                main.switchFragment(HomeFragment(), addToBackStack = true)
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
                main.openStartJapaFlow(fromBanner = fromBanner, bannerId = bannerId)
            }
            else -> LogUtils.logE("DeeplinkHandler", "Unknown in-app page: $page")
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
