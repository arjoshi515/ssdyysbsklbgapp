package com.shreeramarchakaru.ssdyysbsklbgapp.ui.japatracker

import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder

/**
 * Simple client for the Google Apps Script Web App backend.
 * Replace BASE_URL with your deployed Web App URL.
 */
object ApiClient {

    private const val BASE_URL = "https://script.google.com/macros/s/AKfycbzCqwFdBNCopvZRvEKL_P42rNoUfL_EupSSQlbxEV4s4Y2dqNpAiFyWLzUF5eBbg-PlXg/exec"

    private val client = OkHttpClient()
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    interface Callback {
        fun onResult(success: Boolean, data: JSONObject?, error: String?)
    }

    fun getAll(callback: Callback) {
        val request = Request.Builder().url(BASE_URL).get().build()
        execute(request, callback)
    }

    fun search(query: String, callback: Callback) {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "$BASE_URL?name=$encoded"
        val request = Request.Builder().url(url).get().build()
        execute(request, callback)
    }

    fun searchByPhone(phone: String, callback: Callback) {
        val encoded = URLEncoder.encode(phone, "UTF-8")
        val url = "$BASE_URL?action=findMobile&phone=$encoded"

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        execute(request, callback)
    }
    fun insert(json: JSONObject, callback: Callback) {
        val body = json.toString().toRequestBody(JSON_MEDIA_TYPE)
        val request = Request.Builder().url(BASE_URL).post(body).build()
        execute(request, callback)
    }

    fun update(json: JSONObject, callback: Callback) {
        val body = json.toString().toRequestBody(JSON_MEDIA_TYPE)
        val request = Request.Builder().url(BASE_URL).post(body).build()
        execute(request, callback)
    }

    private fun execute(request: Request, callback: Callback) {
        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback.onResult(false, null, e.message)
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    try {
                        val bodyString = it.body?.string() ?: "{}"
                        val json = JSONObject(bodyString)
                        val success = json.optBoolean("success", false)
                        if (success) {
                            callback.onResult(true, json, null)
                        } else {
                            callback.onResult(false, json, json.optString("error", "Unknown error"))
                        }
                    } catch (e: Exception) {
                        callback.onResult(false, null, e.message)
                    }
                }
            }
        })
    }

    /** Converts the "data" array from a response into a list of Record objects. */
    fun parseRecords(json: JSONObject): List<Record> {
        val list = mutableListOf<Record>()
        val arr: JSONArray = json.optJSONArray("data") ?: return list
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                Record(
                    rowNumber = obj.optInt("rowNumber", 0),
                    date = obj.optString("Date", ""),
                    slotNumber = obj.optString("Slot Number", ""),
                    name = obj.optString("Name", ""),
                    phone = obj.optString("Phone number", ""),
                    age = obj.optString("Age", ""),
                    slotTime = obj.optString("Slot Time", ""),
                    japaCount = obj.optInt("JapaCount", 0)
                )
            )
        }
        return list
    }
    fun parseRecord(json: JSONObject): Record? {

        if (!json.optBoolean("success", false)) {
            return null
        }

        val obj = json.optJSONObject("data") ?: return null

        return Record(
            rowNumber = obj.optInt("rowNumber", 0),
            date = obj.optString("Date", ""),
            slotNumber = obj.optString("Slot Number", ""),
            name = obj.optString("Name", ""),
            phone = obj.optString("Phone number", ""),
            age = obj.optString("Age", ""),
            slotTime = obj.optString("Slot Time", ""),
            japaCount = obj.optInt("JapaCount", 0)
        )
    }
}
