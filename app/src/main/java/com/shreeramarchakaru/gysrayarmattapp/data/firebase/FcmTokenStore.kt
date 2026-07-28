package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import android.content.Context
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging
import com.shreeramarchakaru.gysrayarmattapp.common.SharedPref
import com.shreeramarchakaru.gysrayarmattapp.constants.Constants
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.tasks.await

/** Saves FCM token locally and under RTDB `users/{userid}/fcmToken`. */
object FcmTokenStore {

    fun saveLocal(context: Context, token: String) {
        SharedPref.getInstance(context).addToStore(Constants.PUSHTOKEN, token)
    }

    suspend fun syncToRealtimeDb(context: Context, token: String? = null) {
        try {
            val resolved = token
                ?: SharedPref.getInstance(context).getFromStore(Constants.PUSHTOKEN).ifBlank {
                    FirebaseMessaging.getInstance().token.await()
                }
            if (resolved.isBlank()) return
            saveLocal(context, resolved)
            val userid = UserIdentity.userId(context)
            if (userid.isBlank()) return
            FirebaseDatabase.getInstance(Rtdb.DATABASE_URL).reference
                .child("users")
                .child(userid)
                .child("fcmToken")
                .setValue(resolved)
                .await()
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }
}
