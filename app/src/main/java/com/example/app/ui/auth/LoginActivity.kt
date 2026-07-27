package com.example.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.app.HSVJMainActivity
import com.example.app.R
import com.example.app.common.SharedPref
import com.example.app.constants.Constants
import com.example.app.data.database.JapaDatabase
import com.example.app.data.models.User
import com.example.app.databinding.ActivityLoginBinding
import com.example.app.ui.BaseActivity
import com.example.app.utils.LogUtils
import com.example.app.utils.common.LanguageSelectionDialogFragment
import kotlinx.coroutines.launch

class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)
        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]

        binding.viewModel = viewModel
        binding.lifecycleOwner = this

        observeViewModel()
        setupClickListeners()

        testDatabaseConnection()
    }

    private fun observeViewModel() {
        viewModel.loginSuccess.observe(this) { success ->
            if (success) {
                val name = binding.etName.text.toString().trim()
                val mobile = binding.etMobile.text.toString().trim()
                val pref = SharedPref.getInstance(this)
                pref.addToStore(Constants.PROFILE_NAME, name)
                pref.addToStore(Constants.PROFILE_MOBILE, mobile)
                LogUtils.logE("LoginActivity", "Login successful, navigating to HSVJMainActivity Home")
                startActivity(Intent(this, HSVJMainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                LogUtils.logE("LoginActivity", "Login error: $message")
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val mobile = binding.etMobile.text.toString().trim()

            LogUtils.logE("LoginActivity", "Login button clicked with name: $name, mobile: $mobile")
            viewModel.login(name, mobile)
        }

        binding.btnLanguage.setOnClickListener {
            showLanguageDialog()
        }
    }

    private fun showLanguageDialog() {
        val dialog = LanguageSelectionDialogFragment { languageCode ->
            Toast.makeText(this, getString(R.string.language_changed), Toast.LENGTH_SHORT).show()
        }
        dialog.show(supportFragmentManager, "LanguageDialog")
    }

    private fun testDatabaseConnection() {
        lifecycleScope.launch {
            try {
                val database = JapaDatabase.getDatabase(this@LoginActivity)
                val dao = database.japaDao()

                // Test database connection
                val settings = dao.getAllSettings()
                LogUtils.logE("LoginActivity", "Database connection successful. Settings count: ${settings.size}")

                // Test user insertion
                val testUser = User(
                    name = "Test User",
                    mobileNumber = "1234567890",
                    isLoggedIn = false
                )

                val userId = dao.insertUser(testUser)
                LogUtils.logE("LoginActivity", "Test user inserted with ID: $userId")

            } catch (e: Exception) {
                LogUtils.logException(e)
                Toast.makeText(this@LoginActivity, "Database error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}