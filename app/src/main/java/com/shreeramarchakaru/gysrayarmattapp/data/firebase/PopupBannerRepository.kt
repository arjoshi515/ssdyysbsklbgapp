package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import android.content.Context
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.PopupBannerData
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.PopupBannerResponse
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** Home popup banner — RTDB `popup_banner/{roleid}`. */
class PopupBannerRepository(
    private val context: Context,
    private val database: FirebaseDatabase = Rtdb.instance,
    private val gson: Gson = Gson()
) {

    suspend fun loadPopup(
        userid: String = UserIdentity.userId(context),
        roleid: String = UserIdentity.roleId(context)
    ): PopupBannerResponse = withContext(Dispatchers.IO) {
        try {
            val snap = database.reference.child(PATH).child(roleid).get().await()
            if (snap.exists()) {
                return@withContext parse(snapshotToJson(snap))
            }
            val root = database.reference.child(PATH).get().await()
            if (root.exists() && root.hasChild("data")) {
                return@withContext parse(snapshotToJson(root))
            }
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
        PopupBannerResponse()
    }

    private fun snapshotToJson(snapshot: DataSnapshot): String =
        gson.toJson(snapshot.value ?: emptyMap<String, Any>())

    private fun parse(raw: String): PopupBannerResponse {
        return try {
            val root = JsonParser.parseString(raw).asJsonObject
            val dataObj = root.getAsJsonObject("data")
            val data = if (dataObj != null) {
                gson.fromJson(dataObj, PopupBannerData::class.java)
            } else {
                gson.fromJson(root, PopupBannerData::class.java)
            }
            PopupBannerResponse(
                data = data ?: PopupBannerData(),
                status_code = root.get("status_code")?.asString ?: "0",
                status_desc = root.get("status_desc")?.asString ?: "success"
            )
        } catch (e: Exception) {
            LogUtils.logException(e)
            PopupBannerResponse()
        }
    }

    companion object {
        const val PATH = "popup_banner"
    }
}
