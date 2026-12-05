package com.shreeramarchakaru.ssdyysbsklbgapp.ui.auth

import android.app.Application
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthUiMessages
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.AppUser
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository.getInstance(application)

    private val _loginSuccess = MutableLiveData<Boolean>()
    val loginSuccess: LiveData<Boolean> = _loginSuccess

    private val _loggedInUser = MutableLiveData<AppUser?>()
    val loggedInUser: LiveData<AppUser?> = _loggedInUser

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    val isLoading = ObservableBoolean(false)

    fun login(email: String, password: String) {
        _errorMessage.value = ""
        if (!validateLogin(email, password)) return
        isLoading.set(true)
        viewModelScope.launch {
            try {
                val user = authRepository.signInWithEmail(email, password)
                _loggedInUser.value = user
                _loginSuccess.value = true
            } catch (e: Exception) {
                LogUtils.logException(e)
                _errorMessage.value = e.message ?: "Login failed"
            } finally {
                isLoading.set(false)
            }
        }
    }

    fun register(displayName: String, email: String, password: String, phone: String) {
        _errorMessage.value = ""
        if (!validateRegister(displayName, email, password, phone)) return
        isLoading.set(true)
        viewModelScope.launch {
            try {
                val user = authRepository.registerWithEmail(email, password, displayName, phone)
                _loggedInUser.value = user
                _loginSuccess.value = true
            } catch (e: Exception) {
                LogUtils.logException(e)
                _errorMessage.value = AuthUiMessages.message(getApplication(), e)
            } finally {
                isLoading.set(false)
            }
        }
    }

    private fun validateLogin(email: String, password: String): Boolean = when {
        email.isBlank() || !email.contains("@") -> {
            _errorMessage.value = "Please enter a valid email"; false
        }
        password.length < 6 -> {
            _errorMessage.value = "Password must be at least 6 characters"; false
        }
        else -> true
    }

    private fun validateRegister(
        name: String,
        email: String,
        password: String,
        phone: String
    ): Boolean = when {
        name.length < 2 -> {
            _errorMessage.value = "Please enter your name"; false
        }
        phone.filter { it.isDigit() }.length < 10 -> {
            _errorMessage.value = getApplication<Application>().getString(
                com.shreeramarchakaru.ssdyysbsklbgapp.R.string.invalid_mobile
            )
            false
        }
        else -> validateLogin(email, password)
    }
}
