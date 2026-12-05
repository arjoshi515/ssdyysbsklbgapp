package com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase

import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.rolesAllow

data class HomeMenuItem(
    val name: String = "",
    val code: String = "",
    val imageurl: String = "",
    val linkurl: String = "",
    val order: String = "0",
    val linktype: String = "1",
    /** Comma-separated roles; empty = visible to everyone. */
    val roles: String = ""
)

data class HomeBannerItem(
    val bannerid: String = "",
    val filename: String = "",
    val imageurl: String = "",
    val order: String = "0",
    val interval: String = "2",
    val activationdate: String = "",
    val url: String = "",
    /** Comma-separated roles; empty = visible to everyone. */
    val roles: String = ""
)

data class FeedItem(
    val id: Long = 0,
    val title: String = "",
    val dsec: String = "",
    val summery: String = "",
    val imgurl: String = "",
    val linkurl: String = "",
    val linktype: String = "1",
    val roles: String = ""
)

data class SideMenuItem(
    val name: String = "",
    val code: String = "",
    val imageurl: String = "",
    val linkurl: String = "",
    val order: String = "0",
    val linktype: String = "1",
    val roles: String = ""
)

/** RTDB `home_common/japa_dashboard` — embed on Home below Quick Access. */
data class JapaDashboardPlacement(
    val showOnHome: Boolean = true,
    val roles: String = ""
) {
    fun visibleFor(role: UserRole): Boolean = showOnHome && rolesAllow(roles, role)
}

/** Sections 1–3 + side menu from RTDB `home_common` (feeds are a separate API). */
data class HomeConfig(
    val heroImageUrl: String = "",
    val banners: List<HomeBannerItem> = emptyList(),
    val menus: List<HomeMenuItem> = emptyList(),
    val sideMenu: List<SideMenuItem> = emptyList(),
    val japaDashboard: JapaDashboardPlacement = JapaDashboardPlacement(),
    val statusCode: String = "0",
    val statusDesc: String = "success"
)

data class FeedListResponse(
    val feedname: String = "",
    val count: Int = 0,
    val list: List<FeedItem> = emptyList(),
    val status_code: String = "0",
    val status_desc: String = "Success"
)

data class InboxMessage(
    val id: String = "",
    val text: String = "",
    val status: String = "1",
    val transdate: String = "",
    val title: String = "",
    val deeplinkurl: String = "",
    val linktype: String = "1"
)

data class InboxListResponse(
    val List: List<InboxMessage> = emptyList(),
    val count: Int = 0,
    val status_code: String = "0",
    val status_desc: String = "Success"
)

/** Mark-read response — `{ "status_code":"0", "status_desc":"Success." }` */
data class MarkReadResponse(
    val status_code: String = "0",
    val status_desc: String = "Success."
)

data class PopupBannerData(
    val showhomepopup: String = "F",
    val imageurl: String = "",
    val interval: String = "30",
    val deeplinkurl: String = "",
    val linktype: String = "1",
    /** When set, popup is shown once per device until this id changes. */
    val banner_id: String = "",
    val closeBtn: String = ""
)

data class PopupBannerResponse(
    val data: PopupBannerData = PopupBannerData(),
    val status_code: String = "0",
    val status_desc: String = "success"
)

/** RTDB `app_config` — drives AppUpdateDialog on Home. */
data class AppUpdateConfig(
    val minVersionCode: Long = 1,
    val forceUpdate: Boolean = false,
    val title: String = "",
    val description: String = "",
    val buttonText: String = "",
    val skipButtonText: String = ""
)

/**
 * Top-level RTDB content page (same placement style as `app_config`),
 * e.g. `about_us`, `privacy_policy`. Opened via `ALL##REDIRECT##Details##{key}`.
 */
data class StaticPageContent(
    val imgurl: String = "",
    val desc: String = "",
    val title: String = ""
)
