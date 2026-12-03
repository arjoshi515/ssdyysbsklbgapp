package com.shreeramarchakaru.ssdyysbsklbgapp.data.popup

import android.content.Context
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants

/**
 * Remembers popup `banner_id`s that should not be shown again (japa started or close icon).
 * Survives process death via EncryptedSharedPreferences.
 */
object PopupBannerStore {

    @JvmStatic
    fun markConsumed(context: Context, bannerId: String) {
        val id = bannerId.trim()
        if (id.isBlank()) return
        val pref = SharedPref.getInstance(context)
        val ids = consumedIds(pref).toMutableSet()
        ids.add(id)
        pref.addToStore(Constants.POPUP_BANNER_IDS_CONSUMED, ids.joinToString("\n"))
        pref.addToStore(Constants.POPUP_BANNER_ID_CONSUMED, id)
    }

    @JvmStatic
    fun isConsumed(context: Context, bannerId: String): Boolean {
        val id = bannerId.trim()
        if (id.isBlank()) return false
        return id in consumedIds(SharedPref.getInstance(context))
    }

    fun consumeKey(bannerId: String, imageUrl: String = ""): String =
        bannerId.trim().ifBlank { imageUrl.trim() }

    private fun consumedIds(pref: SharedPref): Set<String> {
        val fromSet = pref.getFromStore(Constants.POPUP_BANNER_IDS_CONSUMED)
            .split('\n', ',', ';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val legacy = pref.getFromStore(Constants.POPUP_BANNER_ID_CONSUMED).trim()
        return buildSet {
            addAll(fromSet)
            if (legacy.isNotEmpty()) add(legacy)
        }
    }
}
