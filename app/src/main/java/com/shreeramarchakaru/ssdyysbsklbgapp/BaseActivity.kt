package com.shreeramarchakaru.ssdyysbsklbgapp

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.DisplayMetrics
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import com.bumptech.glide.Glide
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.AnalyticsHelper
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils

/**
 * Everything file-picker / camera / KD-billing / root-detection related from the
 * original BaseActivity was removed — none of it is used by the Japa app.
 * What's left are the pieces every screen in the new app still needs:
 * language switching, generic alert/confirmation dialogs, image loading, and
 * passing deep-link extras (pushdata / promotecontent) along when launching activities.
 */
open class BaseActivity : AppCompatActivity() {

    val PUSHDATA = "pushdata"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onResume() {
        super.onResume()
        try {
            AnalyticsHelper.logScreen(this, this::class.java.simpleName, this::class.java.name)
        } catch (_: Exception) {
        }
    }

    open fun getNavController(): NavController? = null

    /** Override in MainActivity to show the logout confirmation dialog. */
    open fun showLogoutPopUp() {}

    open fun showBottomAlert(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun launchExternalBrowser(link: String?) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
        } catch (e: Exception) {
            LogUtils.logException(e)
            showBottomAlert(e.message ?: "Unable to open link")
        }
    }

    open fun getLocalIntent(aIntent: Intent) {
        if (intent.hasExtra(PUSHDATA) || intent.hasExtra(Constants.PROMOTECONTENT)) {
            aIntent.putExtra(PUSHDATA, intent.getStringExtra(PUSHDATA))
            aIntent.putExtra(Constants.PROMOTECONTENT, intent.getStringExtra(Constants.PROMOTECONTENT))
        }
    }

    open fun launchActivity(cls: Class<*>?) {
        val launchIntent = Intent(this, cls)
        getLocalIntent(launchIntent)
        startActivity(launchIntent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }



    open fun loadImage(context: Activity?, imageView: ImageView?, url: String?, aDrawable: Int) {
        try {
            Glide.with(context ?: this)
                .load(url)
                .placeholder(aDrawable)
                .error(aDrawable)
                .into(imageView!!)
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
    }

    /** Sign the user out and send them back to the login/splash flow. Wire this to FirebaseAuth.signOut(). */
    fun launchLoginActivity() {
        clear()
        finish()
        startActivity(Intent(this, com.shreeramarchakaru.ssdyysbsklbgapp.ui.auth.LoginActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    private fun clear() {
        // TODO: replace with FirebaseAuth.getInstance().signOut() and clear any cached role/user prefs.
        SharedPref.getInstance(this).addToStore("Authorization", "")
    }

    open fun restartApplication() {
        finish()
        overridePendingTransition(0, 0)
        startActivity(intent)
        overridePendingTransition(0, 0)
    }
    fun getSizeByViewport(mSize: Int): Int {
        try {
            val displaymetrics = DisplayMetrics()
            this.getWindowManager().getDefaultDisplay().getMetrics(displaymetrics)
            val mDensity = displaymetrics.density.toDouble()
            val viewPortWidth = displaymetrics.widthPixels.toDouble() / mDensity
            val mWidth = (viewPortWidth * ((mSize / 360f).toDouble() * 100) / 100) * mDensity
            return mWidth.toInt()
        } catch (e: java.lang.Exception) {
            LogUtils.logException(e)
        }
        return 0
    }
}
