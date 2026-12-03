package com.shreeramarchakaru.ssdyysbsklbgapp.common

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import java.io.IOException
import java.security.GeneralSecurityException

class SharedPref(context: Context) {
    private var editor: SharedPreferences.Editor? = null

    private var pref: SharedPreferences? = null
    var context: Context? = null

    init {
        try {
            this.context = context.getApplicationContext()
            if (pref == null) {
                val masterKey: MasterKey? = MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()

                pref = EncryptedSharedPreferences.create(
                    context,
                    "ooredoo_isimpel",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                )
                editor = pref!!.edit()
            }
        } catch (e: GeneralSecurityException) {
            LogUtils.logException(e)
        } catch (e: IOException) {
            LogUtils.logException(e)
        }
    }

    fun addLong(key: String?, value: Long, mode: Boolean) {
        val editor = pref!!.edit()
        if (editor == null) return
        editor.putLong(key, value)

        if (mode) {
            editor.apply()

            return
        }

        editor.commit()
    }


    fun getInteger(key: String?): Int {
        if (pref != null) {
            return pref!!.getInt(key, 0)
        } else {
            return 0
        }
    }

    fun addToStore(key: String?, value: String?) {
        if (editor == null) return

        editor!!.putString(key, value)

        editor!!.apply()
    }

    fun addInteger(key: String?, value: Int) {
        if (editor == null) return

        editor!!.putInt(key, value)
        editor!!.apply()
    }

    fun getFromStore(key: String?): String {
        if (pref != null) {
            return pref!!.getString(key, "")!!
        } else {
            return ""
        }
    }

    fun removeValue(key: String?) {
        if (editor == null) return
        editor!!.remove(key)
        editor!!.commit()
    }

    fun addBoolen(key: String?, value: Boolean) {
        if (editor == null) return
        editor!!.putBoolean(key, value)
        editor!!.commit()
    }

    fun getLong(key: String?): Long {
        if (pref != null) {
            return pref!!.getLong(key, 0)
        } else {
            return 0
        }
    }

    fun addLong(key: String?, value: Long) {
        val editor = pref!!.edit()
        if (editor == null) return
        editor.putLong(key, value)
        editor.apply()
    }

    fun addBoolean(key: String?, value: Boolean) {
        val editor = pref!!.edit()
        if (editor == null) return
        editor.putBoolean(key, value)

        editor.apply()
    }

    fun getBoolean(key: String?): Boolean {
        if (pref != null) {
            return pref!!.getBoolean(key, false)
        } else {
            return false
        }
    }

    fun clearAllPref() {
        try {

            // Clear all preferences
            editor!!.clear()

            editor!!.apply()

        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    companion object {
        private var appPref: SharedPref? = null
        fun getInstance(context: Context): SharedPref {
            if (appPref == null) {
                appPref = SharedPref(context)
            }
            return appPref!!
        }
    }
}