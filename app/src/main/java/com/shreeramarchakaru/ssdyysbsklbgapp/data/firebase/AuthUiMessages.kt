package com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase

import android.content.Context
import com.google.firebase.auth.FirebaseAuthException
import com.shreeramarchakaru.ssdyysbsklbgapp.R

object AuthUiMessages {

    fun message(context: Context, error: Throwable): String {
        val raw = error.message.orEmpty()
        if (raw.contains("CONFIGURATION_NOT_FOUND", ignoreCase = true)) {
            return context.getString(R.string.auth_configuration_not_found)
        }
        val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
        if (code.equals("ERROR_CONFIGURATION_NOT_FOUND", ignoreCase = true)) {
            return context.getString(R.string.auth_configuration_not_found)
        }
        return raw.ifBlank { context.getString(R.string.auth_generic_failed) }
    }
}