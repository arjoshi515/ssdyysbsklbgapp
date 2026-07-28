package com.shreeramarchakaru.gysrayarmattapp.data.models.firebase

/**
 * App roles. Guest is the unauthenticated (or anonymous) state.
 * Persisted on Firestore users/{uid}.role and optionally mirrored in Auth custom claims.
 */
enum class UserRole(val claimValue: String) {
    SUPERADMIN("superadmin"),
    ADMIN("admin"),
    USER("user"),
    GUEST("guest");

    companion object {
        fun from(value: String?): UserRole {
            return entries.firstOrNull {
                it.claimValue.equals(value, ignoreCase = true) || it.name.equals(value, ignoreCase = true)
            } ?: GUEST
        }
    }

    fun canManageRoles(): Boolean = this == SUPERADMIN
    fun canManageHomeConfig(): Boolean = this == SUPERADMIN
    fun canManageFeeds(): Boolean = this == SUPERADMIN || this == ADMIN
    fun canManageJapaTracker(): Boolean = this == SUPERADMIN || this == ADMIN
    fun canInteractWithFeeds(): Boolean = this == SUPERADMIN || this == ADMIN || this == USER
    fun canViewFeeds(): Boolean = true
}
