package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import android.content.Context
import androidx.annotation.StringRes
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository

/** Matches RTDB rules on `koti_nama_japa_2026/participants` (admin/superadmin + signed in). */
object KotiJapaCloudWriteAccess {

    /** @return string resource to show, or null if the current session may write. */
    suspend fun blockReasonRes(context: Context): Int? {
        val auth = AuthRepository.getInstance(context)
        if (!auth.isLoggedIn()) return R.string.japa_tracker_login_for_cloud
        val user = auth.getCurrentAppUser()
        if (!user.role.canManageJapaTracker()) return R.string.japa_tracker_admin_role_required
        return null
    }

    @StringRes
    fun messageResForThrowable(t: Throwable): Int {
        val msg = t.message.orEmpty()
        if (msg.contains("Permission denied", ignoreCase = true)) {
            return R.string.japa_tracker_write_permission_denied
        }
        return R.string.save_failed
    }
}