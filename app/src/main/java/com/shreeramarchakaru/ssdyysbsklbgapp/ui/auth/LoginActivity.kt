package com.shreeramarchakaru.ssdyysbsklbgapp.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModelProvider
import com.shreeramarchakaru.ssdyysbsklbgapp.HSVJMainActivity
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.databinding.ActivityLoginBinding
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.BaseActivity
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.common.LanguageSelectionDialogFragment

class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel
    private var registerMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)
        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]
        binding.viewModel = viewModel
        binding.lifecycleOwner = this

        observeViewModel()
        setupClickListeners()
        applyMode()
        com.shreeramarchakaru.ssdyysbsklbgapp.utils.AnalyticsHelper.logScreen(
            this, "Login", this::class.java.name
        )
    }

    private fun observeViewModel() {
        viewModel.loginSuccess.observe(this) { success ->
            if (success) {
                LogUtils.logE("LoginActivity", "Auth success → Home")
                startActivity(Intent(this, HSVJMainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            }
        }
        viewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            if (registerMode) {
                registerMode = false
                applyMode()
                return@setOnClickListener
            }
            viewModel.login(
                binding.etEmail.text.toString().trim(),
                binding.etPassword.text.toString()
            )
        }
        binding.btnRegister.setOnClickListener {
            if (!registerMode) {
                registerMode = true
                applyMode()
                return@setOnClickListener
            }
            viewModel.register(
                binding.etName.text.toString().trim(),
                binding.etEmail.text.toString().trim(),
                binding.etPassword.text.toString(),
                phone = binding.etPhone.text.toString().trim()
            )
        }
        binding.btnLanguage.setOnClickListener {
            LanguageSelectionDialogFragment {
                Toast.makeText(this, getString(R.string.language_changed), Toast.LENGTH_SHORT).show()
            }.show(supportFragmentManager, "LanguageDialog")
        }
    }

    private fun applyMode() {
        val registerVisible = if (registerMode) View.VISIBLE else View.GONE
        binding.tilName.visibility = registerVisible
        binding.tilPhone.visibility = registerVisible
        binding.btnLogin.text = getString(if (registerMode) R.string.back_to_login else R.string.login)
        binding.btnRegister.text = getString(if (registerMode) R.string.create_account else R.string.register)
    }
}
