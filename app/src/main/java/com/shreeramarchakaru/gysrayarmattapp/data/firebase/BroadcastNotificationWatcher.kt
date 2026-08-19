package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import android.content.Context
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.gson.Gson
import com.shreeramarchakaru.gysrayarmattapp.common.NotificationRenderer
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.InboxMessage
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * When Super Admin writes `notifications/all` (no FCM drain yet), live clients
 * still get a system-tray notification and an idempotent personal inbox upsert.
 * Existing rows at attach time are recorded and not re-notified.
 */
object BroadcastNotificationWatcher {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val gson = Gson()
    private val knownIds = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var started = false

    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        val ref = Rtdb.instance.reference
            .child(NotificationInboxRepository.PATH)
            .child(NotificationInboxRepository.BROADCAST_USER_ID)
            .child("List")

        ref.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.children.forEach { child ->
                    child.key?.let { knownIds += it }
                }
                ref.addChildEventListener(object : ChildEventListener {
                    override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                        val key = snapshot.key.orEmpty()
                        if (key.isBlank() || !knownIds.add(key)) return
                        handleNewBroadcast(app, snapshot, key)
                    }

                    override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
                    override fun onChildRemoved(snapshot: DataSnapshot) {}
                    override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
                    override fun onCancelled(error: DatabaseError) {
                        LogUtils.logE("BroadcastWatch", error.message)
                    }
                })
            }

            override fun onCancelled(error: DatabaseError) {
                LogUtils.logE("BroadcastWatch", error.message)
                started = false
            }
        })
    }

    private fun handleNewBroadcast(app: Context, snapshot: DataSnapshot, key: String) {
        val message = parseMessage(snapshot, key) ?: return
        if (message.title.isBlank() && message.text.isBlank()) return
        scope.launch {
            NotificationInboxRepository(app).upsertFromPush(message.copy(status = "1"))
        }
        val json = JSONObject().apply {
            put("notifyid", message.id)
            put("id", message.id)
            put("title", message.title)
            put("message", message.text)
            put("linkurl", message.deeplinkurl)
            put("deeplinkurl", message.deeplinkurl)
            put("linktype", message.linktype.ifBlank { "1" })
            put("from_push", true)
        }
        NotificationRenderer(app).render(json)
    }

    private fun parseMessage(snapshot: DataSnapshot, key: String): InboxMessage? {
        return try {
            val parsed = gson.fromJson(gson.toJson(snapshot.value), InboxMessage::class.java)
                ?: InboxMessage()
            val id = NotificationInboxRepository.sanitizeNotifyId(
                parsed.id.ifBlank { key }
            )
            if (id.isBlank()) null else parsed.copy(id = id)
        } catch (e: Exception) {
            LogUtils.logException(e)
            null
        }
    }
}
