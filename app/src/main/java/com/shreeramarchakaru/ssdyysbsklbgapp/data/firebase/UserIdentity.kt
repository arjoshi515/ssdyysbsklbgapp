package com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants

/** Resolves userid / roleid for RTDB feed, inbox, and popup requests. */
object UserIdentity {

    fun userId(context: Context): String {
        val pref = SharedPref.getInstance(context).getFromStore(Constants.USER_ID)
        if (pref.isNotBlank()) return pref
        return FirebaseAuth.getInstance().currentUser?.uid.orEmpty()
    }

    fun roleId(context: Context): String {
        val pref = SharedPref.getInstance(context).getFromStore(Constants.ROLE_ID)
        return pref.ifBlank { "732" }
    }

    fun save(context: Context, userId: String, roleId: String) {
        val pref = SharedPref.getInstance(context)
        if (userId.isNotBlank()) pref.addToStore(Constants.USER_ID, userId)
        if (roleId.isNotBlank()) pref.addToStore(Constants.ROLE_ID, roleId)
    }
}
