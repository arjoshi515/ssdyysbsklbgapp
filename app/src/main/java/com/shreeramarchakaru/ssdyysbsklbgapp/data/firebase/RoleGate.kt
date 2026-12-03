package com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase

import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.UserRole

/** Visibility helper: empty roles = all; otherwise must contain claim value. */
fun rolesAllow(rolesCsv: String?, role: UserRole): Boolean {
    val raw = rolesCsv?.trim().orEmpty()
    if (raw.isEmpty()) return true
    val allowed = raw.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }
    if (allowed.isEmpty()) return true
    return allowed.any {
        it == role.claimValue || it == role.name.lowercase() ||
            (it == "all") || (it == "*")
    }
}
