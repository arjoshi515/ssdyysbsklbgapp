package com.shreeramarchakaru.gysrayarmattapp.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.shreeramarchakaru.gysrayarmattapp.HSVJMainActivity
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.databinding.ActivitySplashBinding
import com.shreeramarchakaru.gysrayarmattapp.ui.BaseActivity

/**
 * Splash always enters the Firebase shell ([HSVJMainActivity]).
 * Guests can browse home; login is optional from profile.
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
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, HSVJMainActivity::class.java))
            finish()
        }, 1500)
    }
}
