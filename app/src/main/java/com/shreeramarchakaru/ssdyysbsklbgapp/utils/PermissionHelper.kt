package com.shreeramarchakaru.ssdyysbsklbgapp.utils

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

/**
 * Runtime permissions used by the app.
 * - INTERNET / ACCESS_NETWORK_STATE: normal permissions (no runtime prompt)
 * - POST_NOTIFICATIONS: runtime on API 33+
 * - CAMERA: not required (profile photo uses system picker / GetContent)
 */
object PermissionHelper {

    fun hasPostNotifications(activity: Activity): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun registerPostNotificationsLauncher(
        activity: ComponentActivity,
        onResult: (granted: Boolean) -> Unit = {}
    ): ActivityResultLauncher<String> {
        return activity.registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            onResult(granted)
        }
    }

    fun requestPostNotificationsIfNeeded(
        activity: ComponentActivity,
        launcher: ActivityResultLauncher<String>
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (hasPostNotifications(activity)) return
        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    fun registerPostNotificationsLauncher(
        fragment: Fragment,
        onResult: (granted: Boolean) -> Unit = {}
    ): ActivityResultLauncher<String> {
        return fragment.registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted -> onResult(granted) }
    }
}
