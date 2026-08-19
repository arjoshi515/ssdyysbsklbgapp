package com.shreeramarchakaru.gysrayarmattapp.constants

object Constants {

    const val PUSHTOKEN = "pushtoken"

    /** FCM topic every device joins for broadcast / Console campaigns. */
    const val FCM_TOPIC_ALL_USERS = "all_users"

    const val LANGUAGE = "language"

    const val PROMOTECONTENT = "promocontent"

    const val ACTIONURL = "action_url"

    const val MORE = "more"

    const val ACTION = "action"

    const val SCANNER = "scanner"

    const val PROFILE_NAME = "profile_name"

    const val PROFILE_MOBILE = "profile_mobile"

    const val USER_ID = "userid"

    const val ROLE_ID = "roleid"

    const val PROFILE_PHOTO_PATH = "profile_photo_path"

    const val FORCE_START_JAPA = "forcestartjapa"

    const val FORCE_START_PHONE = "forcestartjapa_phone"

    const val FORCE_START_NAME = "forcestartjapa_name"

    const val FORCE_START_RECORD_JSON = "forcestartjapa_record"

    const val FORCE_START_SEARCH_JSON = "forcestartjapa_search"

    /** Last popup `banner_id` for which the banner-triggered japa flow was started. */
    const val POPUP_BANNER_ID_CONSUMED = "popup_banner_id_consumed"

    /** Newline-separated set of popup `banner_id`s that must not be shown again. */
    const val POPUP_BANNER_IDS_CONSUMED = "popup_banner_ids_consumed"

}