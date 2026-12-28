package com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase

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
            if (value.isNullOrBlank()) return GUEST
            val normalized = value.trim().lowercase()
                .replace(" ", "")
                .replace("_", "")
                .replace("-", "")
            return entries.firstOrNull {
                it.claimValue.replace("_", "") == normalized ||
                    it.name.lowercase().replace("_", "") == normalized
            } ?: GUEST
        }
    }

    fun canManageRoles(): Boolean = this == SUPERADMIN
    fun canManageHomeConfig(): Boolean = this == SUPERADMIN
    fun canManageFeeds(): Boolean = this == SUPERADMIN || this == ADMIN
    /** Upcoming events CMS — Admin + Super Admin. */
    fun canManageEvents(): Boolean = this == SUPERADMIN || this == ADMIN
    fun canManageJapaTracker(): Boolean = this == SUPERADMIN || this == ADMIN
    /** Japa category list, title, and mantra in `app_config/japa_categories`. */
    fun canManageJapaCategories(): Boolean = this == SUPERADMIN || this == ADMIN
    fun canEnqueuePush(): Boolean = this == SUPERADMIN
    fun canInteractWithFeeds(): Boolean = this == SUPERADMIN || this == ADMIN || this == USER
    fun canViewFeeds(): Boolean = true

    fun hasAdminHubAccess(): Boolean =
        canManageHomeConfig() ||
            canManageFeeds() ||
            canManageEvents() ||
            canManageJapaTracker() ||
            canManageJapaCategories() ||
            canEnqueuePush()
}
