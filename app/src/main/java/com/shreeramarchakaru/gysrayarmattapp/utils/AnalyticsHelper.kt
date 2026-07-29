package com.shreeramarchakaru.gysrayarmattapp.utils

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

object AnalyticsHelper {

    fun logScreen(context: Context, screenName: String, screenClass: String) {
        try {
            val analytics = FirebaseAnalytics.getInstance(context.applicationContext)
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
            }
            analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    fun logEvent(context: Context, name: String, params: Bundle? = null) {
        try {
            FirebaseAnalytics.getInstance(context.applicationContext).logEvent(name, params)
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }
}
