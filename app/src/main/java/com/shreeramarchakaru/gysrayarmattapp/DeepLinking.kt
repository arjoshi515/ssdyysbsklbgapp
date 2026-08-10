package com.shreeramarchakaru.gysrayarmattapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.shreeramarchakaru.gysrayarmattapp.constants.Constants
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils

/**
 * Trampoline for push taps / external deep links → [HSVJMainActivity].
 */
class DeepLinking : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val source = intent ?: return finish()
        try {
            val payload = DeeplinkHandler.pushPayloadFromIntent(source)
            val launchIntent = Intent(this, HSVJMainActivity::class.java).apply {
                source.data?.let { putExtra(Constants.PROMOTECONTENT, it.toString()) }
                if (payload != null) {
                    putExtra("pushdata", payload.toString())
                }
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(launchIntent)
        } catch (e: Exception) {
            LogUtils.logException(e)
        }
        finish()
    }
}
