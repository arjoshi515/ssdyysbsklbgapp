package com.shreeramarchakaru.ssdyysbsklbgapp.data.forcejapa

import android.content.Context
import com.google.gson.Gson
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker.Record
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import org.json.JSONObject
import java.io.File

/**
 * Persists STARTJAPA session (phone dialog → search → complete → ApiClient update/insert).
 * SharedPref flag + local file `forcestartjapa.json`.
 * Set for every STARTJAPA phone continue; not used by the normal JAPA menu.
 */
object ForceStartJapaStore {

    private const val FILE_NAME = "forcestartjapa.json"
    private val gson = Gson()

    fun isActive(context: Context): Boolean =
        SharedPref.getInstance(context).getFromStore(Constants.FORCE_START_JAPA)
            .equals("true", ignoreCase = true)

    fun save(
        context: Context,
        phone: String,
        record: Record?,
        rawSearchJson: String = ""
    ) {
        val pref = SharedPref.getInstance(context)
        pref.addToStore(Constants.FORCE_START_JAPA, "true")
        pref.addToStore(Constants.FORCE_START_PHONE, phone)
        pref.addToStore(Constants.FORCE_START_NAME, record?.name.orEmpty())
        pref.addToStore(Constants.FORCE_START_RECORD_JSON, record?.let { gson.toJson(it) }.orEmpty())
        if (rawSearchJson.isNotBlank()) {
            pref.addToStore(Constants.FORCE_START_SEARCH_JSON, rawSearchJson)
        }
        try {
            val payload = JSONObject().apply {
                put("active", true)
                put("phone", phone)
                put("name", record?.name.orEmpty())
                put("rowNumber", record?.rowNumber ?: 0)
                put("slotNumber", record?.slotNumber.orEmpty())
                put("age", record?.age.orEmpty())
                put("slotTime", record?.slotTime.orEmpty())
                put("japaCount", record?.japaCount ?: 0)
                put("hasRecord", record != null)
            }
            File(context.filesDir, FILE_NAME).writeText(payload.toString())
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    fun getPhone(context: Context): String =
        SharedPref.getInstance(context).getFromStore(Constants.FORCE_START_PHONE)

    fun getName(context: Context): String =
        SharedPref.getInstance(context).getFromStore(Constants.FORCE_START_NAME)

    fun getRecord(context: Context): Record? {
        val json = SharedPref.getInstance(context).getFromStore(Constants.FORCE_START_RECORD_JSON)
        if (json.isBlank()) return null
        return try {
            gson.fromJson(json, Record::class.java)
        } catch (e: Exception) {
            LogUtils.logException(e)
            null
        }
    }

    fun clear(context: Context) {
        val pref = SharedPref.getInstance(context)
        pref.removeValue(Constants.FORCE_START_JAPA)
        pref.removeValue(Constants.FORCE_START_PHONE)
        pref.removeValue(Constants.FORCE_START_NAME)
        pref.removeValue(Constants.FORCE_START_RECORD_JSON)
        pref.removeValue(Constants.FORCE_START_SEARCH_JSON)
        try {
            File(context.filesDir, FILE_NAME).delete()
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }
}
