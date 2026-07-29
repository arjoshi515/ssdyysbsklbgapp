package com.shreeramarchakaru.gysrayarmattapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.shreeramarchakaru.gysrayarmattapp.constants.Constants
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import org.json.JSONObject

/**
 * Central deep-link router.
 *
 * linktype:
 *   1 - in-app  -> ALL##REDIRECT##<PAGE>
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
        val linkUrl = item.optString("linkurl").ifEmpty { item.optString("url") }
        val linkType = item.optString("linktype", TYPE_IN_APP)
        val title = item.optString("title", item.optString("name"))
        route(activity, linkUrl, linkType, title, item)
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
        val page = if (linkUrl.lowercase().contains("redirect")) {
            linkUrl.split("##").getOrElse(2) { linkUrl }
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
            "LOGOUT" -> main.showLogoutPopUp()
            "ADMIN", "ADMINHUB" -> main.openAdmin()
            "STARTJAPA" -> main.openStartJapaFlow()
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
