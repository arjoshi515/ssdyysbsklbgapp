package com.example.app.data.models.firebase

data class AppUser(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.GUEST,
    val photoUrl: String = ""
)
