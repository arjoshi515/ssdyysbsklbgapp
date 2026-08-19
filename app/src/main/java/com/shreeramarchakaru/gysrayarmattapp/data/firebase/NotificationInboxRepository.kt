package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import android.content.Context
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.InboxListResponse
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.InboxMessage
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.MarkReadResponse
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest

/**
 * Notification inbox + mark-read.
 *
 * Shared broadcasts live at `notifications/all` (no role filter).
 * Per-user copies / read state live at `notifications/{userid}`.
 * [loadInbox] merges both; a personal row's status wins. Same title+text+link
 * collapse to one row so repeated taps cannot create duplicates.
 */
class NotificationInboxRepository(
    private val context: Context,
    private val database: FirebaseDatabase = Rtdb.instance,
    private val gson: Gson = Gson()
) {

    suspend fun loadInbox(
        userid: String = UserIdentity.userId(context),
        @Suppress("UNUSED_PARAMETER") roleid: String = UserIdentity.roleId(context)
    ): InboxListResponse = withContext(Dispatchers.IO) {
        try {
            val broadcast = loadMessages(BROADCAST_USER_ID)
            val personal = if (userid.isNotBlank()) loadMessages(userid) else emptyList()
            val list = mergeInbox(broadcast, personal)
            InboxListResponse(
                List = list,
                count = list.size,
                status_code = "0",
                status_desc = "Success"
            )
        } catch (e: Exception) {
            LogUtils.logException(e)
            InboxListResponse(
                status_code = "1",
                status_desc = e.message ?: "Failed"
            )
        }
    }

    /**
     * Mark message read — request shape:
     * `{ userid, roleid, id, status: "2" }`
     * Response: `{ status_code:"0", status_desc:"Success." }`
     *
     * Writes a personal copy so broadcast rows stay unread for other users.
     */
    suspend fun markRead(
        id: String,
        status: String = "2",
        userid: String = UserIdentity.userId(context),
        @Suppress("UNUSED_PARAMETER") roleid: String = UserIdentity.roleId(context)
    ): MarkReadResponse = withContext(Dispatchers.IO) {
        val safeId = sanitizeNotifyId(id)
        if (userid.isBlank() || safeId.isBlank()) {
            return@withContext MarkReadResponse("1", "Missing userid or id")
        }
        try {
            val personal = loadMessages(userid)
            val source = personal.firstOrNull { it.id == safeId }
                ?: loadMessages(BROADCAST_USER_ID).firstOrNull { it.id == safeId }
            if (source != null) {
                writeMessage(userid, source.copy(id = source.id.ifBlank { safeId }, status = status))
            } else {
                database.reference.child(PATH).child(userid)
                    .child("List").child(safeId).child("status").setValue(status).await()
            }
            MarkReadResponse("0", "Success.")
        } catch (e: Exception) {
            LogUtils.logException(e)
            MarkReadResponse("1", e.message ?: "Failed")
        }
    }

    /**
     * Persist / upsert an inbox row when an FCM push or tray/inbox tap arrives.
     * Reuses an existing row with the same id or same title+text+link so repeats
     * never create a second record. Keeps status if already read.
     */
    suspend fun upsertFromPush(
        message: InboxMessage,
        userid: String = UserIdentity.userId(context)
    ) = withContext(Dispatchers.IO) {
        if (userid.isBlank()) return@withContext
        try {
            val personal = loadMessages(userid)
            val broadcast = loadMessages(BROADCAST_USER_ID)
            val existing = findExisting(message, personal, broadcast) ?: return@withContext
            val status = if (existing.status == "2" || message.status == "2") "2" else "1"
            val transdate = existing.transdate.ifBlank { message.transdate }
            writeMessage(
                userid,
                message.copy(
                    id = existing.id,
                    status = status,
                    transdate = transdate,
                    title = message.title.ifBlank { existing.title },
                    text = message.text.ifBlank { existing.text },
                    deeplinkurl = message.deeplinkurl.ifBlank { existing.deeplinkurl },
                    linktype = message.linktype.ifBlank { existing.linktype }
                )
            )
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    private fun findExisting(
        incoming: InboxMessage,
        personal: List<InboxMessage>,
        broadcast: List<InboxMessage>
    ): InboxMessage? {
        val safeId = sanitizeNotifyId(incoming.id)
        val fp = fingerprint(incoming)
        personal.firstOrNull { it.id == safeId && safeId.isNotBlank() }?.let { return it }
        broadcast.firstOrNull { it.id == safeId && safeId.isNotBlank() }?.let {
            return it.copy(id = safeId)
        }
        if (fp.isNotBlank()) {
            personal.firstOrNull { fingerprint(it) == fp }?.let { return it }
            broadcast.firstOrNull { fingerprint(it) == fp }?.let {
                return it.copy(id = it.id.ifBlank { safeId })
            }
        }
        if (safeId.isBlank()) return null
        return incoming.copy(id = safeId)
    }

    private suspend fun writeMessage(userid: String, message: InboxMessage) {
        val id = sanitizeNotifyId(message.id)
        if (id.isBlank()) return
        database.reference.child(PATH).child(userid)
            .child("List").child(id)
            .setValue(inboxMap(message.copy(id = id)))
            .await()
    }

    private suspend fun loadMessages(bucket: String): List<InboxMessage> {
        val snap = database.reference.child(PATH).child(bucket).get().await()
        if (!snap.exists()) return emptyList()
        return parse(snapshotToJson(snap)).List
    }

    private fun snapshotToJson(snapshot: DataSnapshot): String =
        gson.toJson(snapshot.value ?: emptyMap<String, Any>())

    private fun parse(raw: String): InboxListResponse {
        val root = JsonParser.parseString(raw).asJsonObject
        val listEl = root.get("List") ?: root.get("list")
        val list = parseMessages(listEl)
        return InboxListResponse(
            List = list,
            count = root.get("count")?.asInt ?: list.size,
            status_code = root.get("status_code")?.asString ?: "0",
            status_desc = root.get("status_desc")?.asString ?: "Success"
        )
    }

    private fun parseMessages(element: JsonElement?): List<InboxMessage> {
        if (element == null || element.isJsonNull) return emptyList()
        return try {
            when {
                element.isJsonArray -> {
                    gson.fromJson(element, object : TypeToken<List<InboxMessage>>() {}.type)
                        ?: emptyList()
                }
                element.isJsonObject -> {
                    element.asJsonObject.entrySet().map { (key, value) ->
                        val obj = value.asJsonObject
                        if (!obj.has("id")) obj.addProperty("id", key)
                        gson.fromJson(obj, InboxMessage::class.java)
                    }.sortedByDescending { it.transdate }
                }
                else -> emptyList()
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
            emptyList()
        }
    }

    companion object {
        const val PATH = "notifications"
        /** Shared inbox bucket for broadcasts (no role filter). */
        const val BROADCAST_USER_ID = "all"

        fun sanitizeNotifyId(raw: String?): String {
            if (raw.isNullOrBlank()) return ""
            return raw.trim().replace(Regex("[.#$\\[\\]/]"), "_")
        }

        fun resolveNotifyId(vararg candidates: String?): String {
            for (c in candidates) {
                val sanitized = sanitizeNotifyId(c)
                if (sanitized.isNotBlank()) return sanitized
            }
            return ""
        }

        fun newNotifyId(): String = System.currentTimeMillis().toString()

        fun contentNotifyId(title: String, text: String, linkurl: String): String {
            val raw = "${title.trim()}|${text.trim()}|${linkurl.trim()}"
            if (raw == "||") return ""
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(raw.toByteArray(Charsets.UTF_8))
            return "c" + digest.take(8).joinToString("") { "%02x".format(it) }
        }

        fun stableNotifyId(
            title: String,
            text: String,
            linkurl: String,
            vararg candidates: String?
        ): String {
            return resolveNotifyId(*candidates).ifBlank { contentNotifyId(title, text, linkurl) }
        }

        fun fingerprint(message: InboxMessage): String =
            fingerprint(message.title, message.text, message.deeplinkurl)

        fun fingerprint(title: String, text: String, linkurl: String): String {
            val raw = "${title.trim()}|${text.trim()}|${linkurl.trim()}"
            if (raw == "||") return ""
            return raw.lowercase()
        }

        fun inboxMap(message: InboxMessage): Map<String, String> = mapOf(
            "id" to sanitizeNotifyId(message.id),
            "text" to message.text,
            "status" to message.status,
            "transdate" to message.transdate,
            "title" to message.title,
            "deeplinkurl" to message.deeplinkurl,
            "linktype" to message.linktype.ifBlank { "1" }
        )

        fun mergeInbox(
            broadcast: List<InboxMessage>,
            personal: List<InboxMessage>
        ): List<InboxMessage> {
            val personalById = personal.associateBy { it.id }
            val seen = mutableSetOf<String>()
            val merged = ArrayList<InboxMessage>(broadcast.size + personal.size)
            for (item in broadcast) {
                if (item.id.isBlank()) continue
                seen += item.id
                val local = personalById[item.id]
                merged += if (local != null && local.status.isNotBlank()) {
                    item.copy(status = local.status)
                } else {
                    item
                }
            }
            for (item in personal) {
                if (item.id.isNotBlank() && item.id !in seen) merged += item
            }
            val byFingerprint = LinkedHashMap<String, InboxMessage>()
            val noFingerprint = ArrayList<InboxMessage>()
            for (item in merged) {
                val fp = fingerprint(item)
                if (fp.isBlank()) {
                    noFingerprint += item
                    continue
                }
                val prev = byFingerprint[fp]
                byFingerprint[fp] = if (prev == null) item else preferDuplicate(prev, item)
            }
            return (byFingerprint.values + noFingerprint).sortedByDescending { it.transdate }
        }

        private fun preferDuplicate(a: InboxMessage, b: InboxMessage): InboxMessage {
            val read = if (a.status == "2" || b.status == "2") "2" else a.status.ifBlank { b.status }
            val keep = when {
                a.status == "2" && b.status != "2" -> a
                b.status == "2" && a.status != "2" -> b
                a.id.startsWith("c") && !b.id.startsWith("c") -> b
                else -> a
            }
            return keep.copy(status = read)
        }
    }
}
