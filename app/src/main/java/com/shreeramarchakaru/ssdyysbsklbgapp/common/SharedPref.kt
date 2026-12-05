package com.shreeramarchakaru.ssdyysbsklbgapp.common

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import java.security.GeneralSecurityException
import javax.crypto.AEADBadTagException

class SharedPref(context: Context) {

    private var editor: SharedPreferences.Editor? = null
    private var pref: SharedPreferences? = null
    var context: Context? = null

    init {
        val appContext = context.applicationContext
        this.context = appContext
        pref = openEncryptedPrefs(appContext)
        editor = pref?.edit()
    }

    private fun openEncryptedPrefs(appContext: Context): SharedPreferences? {
        return try {
            createEncryptedPrefs(appContext)
        } catch (e: Exception) {
            if (isRecoverableCryptoFailure(e)) {
                LogUtils.logE("SharedPref", "Encrypted prefs corrupt — resetting ($PREFS_FILE)")
                appContext.deleteSharedPreferences(PREFS_FILE)
                try {
                    createEncryptedPrefs(appContext)
                } catch (retry: Exception) {
                    LogUtils.logException(retry)
                    null
                }
            } else {
                LogUtils.logException(e)
                null
            }
        }
    }

    private fun createEncryptedPrefs(appContext: Context): SharedPreferences {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            appContext,
            PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private fun isRecoverableCryptoFailure(e: Exception): Boolean {
        if (e is AEADBadTagException) return true
        if (e is GeneralSecurityException) {
            val msg = e.message.orEmpty()
            if (msg.contains("VERIFICATION_FAILED", ignoreCase = true)) return true
            if (msg.contains("Signature/MAC verification failed", ignoreCase = true)) return true
        }
        return e.cause?.let { isRecoverableCryptoFailure(it as? Exception ?: return@let false) } == true
    }

    fun addLong(key: String?, value: Long, mode: Boolean) {
        val ed = pref?.edit() ?: return
        ed.putLong(key, value)
        if (mode) ed.apply() else ed.commit()
    }

    fun getInteger(key: String?): Int = pref?.getInt(key, 0) ?: 0

    fun addToStore(key: String?, value: String?) {
        val ed = pref?.edit() ?: return
        ed.putString(key, value)
        ed.apply()
    }

    fun addInteger(key: String?, value: Int) {
        val ed = pref?.edit() ?: return
        ed.putInt(key, value)
        ed.apply()
    }

    fun getFromStore(key: String?): String = pref?.getString(key, "").orEmpty()

    fun removeValue(key: String?) {
        val ed = pref?.edit() ?: return
        ed.remove(key)
        ed.commit()
    }

    fun addBoolen(key: String?, value: Boolean) {
        val ed = pref?.edit() ?: return
        ed.putBoolean(key, value)
        ed.commit()
    }

    fun getLong(key: String?): Long = pref?.getLong(key, 0) ?: 0

    fun addLong(key: String?, value: Long) {
        val ed = pref?.edit() ?: return
        ed.putLong(key, value)
        ed.apply()
    }

    fun addBoolean(key: String?, value: Boolean) {
        val ed = pref?.edit() ?: return
        ed.putBoolean(key, value)
        ed.apply()
    }

    fun getBoolean(key: String?): Boolean = pref?.getBoolean(key, false) ?: false

    fun clearAllPref() {
        try {
            pref?.edit()?.clear()?.apply()
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    companion object {
        private const val PREFS_FILE = "ooredoo_isimpel"

        @Volatile
        private var appPref: SharedPref? = null

        fun getInstance(context: Context): SharedPref {
            return appPref ?: synchronized(this) {
                appPref ?: SharedPref(context).also { appPref = it }
            }
        }
    }
}