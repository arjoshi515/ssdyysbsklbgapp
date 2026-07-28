package com.shreeramarchakaru.gysrayarmattapp.firebase

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.common.NotificationRenderer
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.FcmTokenStore
import com.shreeramarchakaru.gysrayarmattapp.data.firebase.NotificationInboxRepository
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.InboxMessage
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AppFirebaseMessagingService : FirebaseMessagingService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        LogUtils.logE("FCM", "token=$token")
        FcmTokenStore.saveLocal(this, token)
        scope.launch { FcmTokenStore.syncToRealtimeDb(this@AppFirebaseMessagingService, token) }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        try {
            val json = JSONObject()
            message.data.forEach { (k, v) -> json.put(k, v) }

            // Normalize sample push fields for NotificationRenderer + DeeplinkHandler
            if (!json.has("title")) {
                json.put("title", message.notification?.title ?: getString(R.string.app_name))
            }
            if (!json.has("message")) {
                json.put(
                    "message",
                    message.notification?.body
                        ?: json.optString("text")
                )
            }
            if (!json.has("linkurl") && json.has("deeplinkurl")) {
                json.put("linkurl", json.optString("deeplinkurl"))
            }

            scope.launch {
                val notifyId = json.optString("notifyid").ifBlank { json.optString("id") }
                if (notifyId.isNotBlank()) {
                    NotificationInboxRepository(this@AppFirebaseMessagingService).upsertFromPush(
                        InboxMessage(
                            id = notifyId,
                            text = json.optString("message"),
                            status = "1",
                            transdate = SimpleDateFormat(
                                "M/d/yyyy h:mm:ss a",
                                Locale.ENGLISH
                            ).format(Date()),
                            title = json.optString("title"),
                            deeplinkurl = json.optString("linkurl"),
                            linktype = json.optString("linktype", "1")
                        )
                    )
                }
            }

            NotificationRenderer(applicationContext).render(json)
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }
}
