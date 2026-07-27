package com.example.app.data.models.firebase

data class HomeMenuItem(
    val name: String = "",
    val code: String = "",
    val imageurl: String = "",
    val linkurl: String = "",
    val order: String = "0",
    val linktype: String = "1"
)

data class HomeBannerItem(
    val bannerid: String = "",
    val filename: String = "",
    val imageurl: String = "",
    val order: String = "0",
    val interval: String = "2",
    val activationdate: String = "",
    val url: String = ""
)

data class FeedItem(
    val id: Long = 0,
    val title: String = "",
    val dsec: String = "",
    val summery: String = "",
    val imgurl: String = "",
    val linkurl: String = "",
    val linktype: String = "1"
)

data class SideMenuItem(
    val name: String = "",
    val code: String = "",
    val imageurl: String = "",
    val linkurl: String = "",
    val order: String = "0",
    val linktype: String = "1"
)

data class HomeConfig(
    val heroImageUrl: String = "",
    val banners: List<HomeBannerItem> = emptyList(),
    val menus: List<HomeMenuItem> = emptyList(),
    val feeds: List<FeedItem> = emptyList(),
    val sideMenu: List<SideMenuItem> = emptyList()
)
