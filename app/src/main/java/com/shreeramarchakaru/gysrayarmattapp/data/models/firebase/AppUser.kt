package com.shreeramarchakaru.gysrayarmattapp.data.models.firebase

data class AppUser(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.GUEST,
    /** Used for feeds / popup_banner path key (e.g. "732"). */
    val roleid: String = "732",
    val photoUrl: String = ""
)
