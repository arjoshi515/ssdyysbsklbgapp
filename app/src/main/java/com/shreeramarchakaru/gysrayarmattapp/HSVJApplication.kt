package com.shreeramarchakaru.gysrayarmattapp

import android.app.Activity
import android.app.Application.ActivityLifecycleCallbacks
import android.os.Bundle
import androidx.multidex.MultiDexApplication
import com.google.firebase.FirebaseApp

class HSVJApplication : MultiDexApplication(), ActivityLifecycleCallbacks {

    private var isMainActivityVisible = false

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        registerActivityLifecycleCallbacks(this)
    }

    fun isMainActivityVisible(): Boolean = isMainActivityVisible

    override fun onActivityStarted(activity: Activity) {
        if (activity is HSVJMainActivity) isMainActivityVisible = true
    }

    override fun onActivityStopped(activity: Activity) {
        if (activity is HSVJMainActivity) isMainActivityVisible = false
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
