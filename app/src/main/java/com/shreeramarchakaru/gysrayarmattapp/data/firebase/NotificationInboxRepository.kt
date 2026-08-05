package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import android.content.Context
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.JsonArray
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

/**
 * Notification inbox + mark-read — RTDB `notifications/{userid}`.
 *
 * Logical request shapes (client resolves userid/roleid via [UserIdentity]):
 * - List: `{ userid, roleid }` → [InboxListResponse]
 * - Mark read: `{ userid, roleid, id, status:"2" }` → [MarkReadResponse]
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
        if (userid.isBlank()) {
            return@withContext InboxListResponse(
                status_code = "1",
                status_desc = "Missing userid"
            )
        }
        try {
            val snap = database.reference.child(PATH).child(userid).get().await()
            if (snap.exists()) {
                return@withContext parse(snapshotToJson(snap))
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
            return@withContext InboxListResponse(
                status_code = "1",
                status_desc = e.message ?: "Failed"
            )
        }
        InboxListResponse()
    }

    /**
     * Mark message read — request shape:
     * `{ userid, roleid, id, status: "2" }`
     * Response: `{ status_code:"0", status_desc:"Success." }`
     */
    suspend fun markRead(
        id: String,
        status: String = "2",
        userid: String = UserIdentity.userId(context),
        @Suppress("UNUSED_PARAMETER") roleid: String = UserIdentity.roleId(context)
    ): MarkReadResponse = withContext(Dispatchers.IO) {
        if (userid.isBlank() || id.isBlank()) {
            return@withContext MarkReadResponse("1", "Missing userid or id")
        }
        try {
            val base = database.reference.child(PATH).child(userid)
            val listSnap = base.child("List").get().await()
            when {
                listSnap.hasChild(id) -> {
                    base.child("List").child(id).child("status").setValue(status).await()
                }
                else -> {
                    // Array-style List: find index by id field
                    val children = listSnap.children.toList()
                    val index = children.indexOfFirst {
                        it.child("id").getValue(String::class.java) == id ||
                            it.key == id
                    }
                    if (index >= 0) {
                        base.child("List").child(index.toString()).child("status")
                            .setValue(status).await()
                    } else {
                        base.child("List").child(id).child("status").setValue(status).await()
                    }
                }
            }
            MarkReadResponse("0", "Success.")
        } catch (e: Exception) {
            LogUtils.logException(e)
            MarkReadResponse("1", e.message ?: "Failed")
        }
    }

    /** Persist / upsert an inbox row when an FCM push arrives (keeps status if already read). */
    suspend fun upsertFromPush(
        message: InboxMessage,
        userid: String = UserIdentity.userId(context)
    ) = withContext(Dispatchers.IO) {
        if (userid.isBlank() || message.id.isBlank()) return@withContext
        try {
            val ref = database.reference.child(PATH).child(userid).child("List").child(message.id)
            val existingStatus = ref.child("status").get().await().getValue(String::class.java)
            val toWrite = if (existingStatus == "2") message.copy(status = "2") else message
            ref.setValue(toWrite).await()
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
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
    }
}
