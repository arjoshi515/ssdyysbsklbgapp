package com.shreeramarchakaru.ssdyysbsklbgapp.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.shreeramarchakaru.ssdyysbsklbgapp.DeeplinkHandler
import com.shreeramarchakaru.ssdyysbsklbgapp.HSVJMainActivity
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ActivitySplashBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.BaseActivity

/**
 * Splash always enters the Firebase shell ([HSVJMainActivity]).
 * Guests can browse home; login is optional from profile.
 *
 * When launched from an FCM system-tray tap (notification+data while backgrounded),
 * forwards push extras so [DeeplinkHandler] can route after splash.
 */
class SplashActivity : BaseActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_splash)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val mainIntent = Intent(this, HSVJMainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            intent.data?.let { putExtra(Constants.PROMOTECONTENT, it.toString()) }
            intent.getStringExtra(Constants.PROMOTECONTENT)?.let {
                putExtra(Constants.PROMOTECONTENT, it)
            }
            DeeplinkHandler.pushPayloadFromIntent(intent)?.let {
                putExtra("pushdata", it.toString())
            }
        }
        val hasPush = mainIntent.hasExtra("pushdata") ||
            mainIntent.hasExtra(Constants.PROMOTECONTENT)
        val delayMs = if (hasPush) 0L else 1500L

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(mainIntent)
            finish()
        }, delayMs)
    }
}
