package com.example.app.firebase

import com.example.app.R
import com.example.app.common.NotificationRenderer
import com.example.app.utils.LogUtils
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import org.json.JSONObject

class AppFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        LogUtils.logE("FCM", "token=$token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        try {
            val json = JSONObject()
            message.data.forEach { (k, v) -> json.put(k, v) }
            if (!json.has("title")) {
                json.put("title", message.notification?.title ?: getString(R.string.app_name))
            }
            if (!json.has("message")) {
                json.put("message", message.notification?.body.orEmpty())
            }
            NotificationRenderer(applicationContext).render(json)
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }
}
