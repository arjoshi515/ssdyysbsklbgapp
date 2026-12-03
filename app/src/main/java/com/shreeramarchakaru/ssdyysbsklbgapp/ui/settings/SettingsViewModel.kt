package com.shreeramarchakaru.ssdyysbsklbgapp.ui.settings

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.shreeramarchakaru.ssdyysbsklbgapp.R
import com.shreeramarchakaru.ssdyysbsklbgapp.common.SharedPref
import com.shreeramarchakaru.ssdyysbsklbgapp.constants.Constants
import com.shreeramarchakaru.ssdyysbsklbgapp.data.database.JapaDatabase
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.AppUser
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.firebase.UserRole
import com.shreeramarchakaru.ssdyysbsklbgapp.data.repository.JapaRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LanguageManager
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: JapaRepository
    private val authRepository = AuthRepository.getInstance(application)
    private val languageManager = LanguageManager.getInstance()
    private val sharedPref = SharedPref.getInstance(application)

    private val _profileName = MutableLiveData("")
    val profileName: LiveData<String> = _profileName

    private val _profileMobile = MutableLiveData("")
    val profileMobile: LiveData<String> = _profileMobile

    private val _profileEmail = MutableLiveData("")
    val profileEmail: LiveData<String> = _profileEmail

    private val _profileRoleLabel = MutableLiveData("")
    val profileRoleLabel: LiveData<String> = _profileRoleLabel

    private val _photoPath = MutableLiveData("")
    val photoPath: LiveData<String> = _photoPath

    private val _canAccessAdmin = MutableLiveData(false)
    val canAccessAdmin: LiveData<Boolean> = _canAccessAdmin

    private val _japaIncrement = MutableLiveData<Int>()
    val japaIncrement: LiveData<Int> = _japaIncrement

    private val _currentLanguage = MutableLiveData<String>()
    val currentLanguage: LiveData<String> = _currentLanguage

    private val _logoutSuccess = MutableLiveData<Boolean>()
    val logoutSuccess: LiveData<Boolean> = _logoutSuccess

    private val _showIncrementDialog = MutableLiveData<Boolean>()
    val showIncrementDialog: LiveData<Boolean> = _showIncrementDialog

    private val _showLanguageDialog = MutableLiveData<Boolean>()
    val showLanguageDialog: LiveData<Boolean> = _showLanguageDialog

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val _uploading = MutableLiveData(false)
    val uploading: LiveData<Boolean> = _uploading

    private var currentUser: AppUser = AppUser()

    init {
        val database = JapaDatabase.getDatabase(application)
        repository = JapaRepository(database.japaDao())
        loadProfile()
        loadJapaIncrement()
        loadCurrentLanguage()
    }

    fun loadProfile() {
        viewModelScope.launch {
            val appUser = authRepository.getCurrentAppUser()
            currentUser = appUser
            val roomUser = repository.getLoggedInUser()
            val name = appUser.displayName.ifBlank {
                sharedPref.getFromStore(Constants.PROFILE_NAME).ifBlank { roomUser?.name.orEmpty() }
            }
            val mobile = appUser.phone.ifBlank {
                sharedPref.getFromStore(Constants.PROFILE_MOBILE).ifBlank {
                    roomUser?.mobileNumber.orEmpty()
                }
            }
            _profileName.value = name
            _profileMobile.value = mobile
            _profileEmail.value = appUser.email
            _profileRoleLabel.value = getApplication<Application>().getString(
                R.string.role_label,
                appUser.role.claimValue
            )
            _photoPath.value = sharedPref.getFromStore(Constants.PROFILE_PHOTO_PATH)
            _canAccessAdmin.value =
                appUser.role.canManageFeeds() || appUser.role.canManageHomeConfig()
        }
    }

    private fun loadJapaIncrement() {
        viewModelScope.launch {
            _japaIncrement.value = repository.getJapaIncrement()
        }
    }

    private fun loadCurrentLanguage() {
        val languageCode = languageManager.getLanguage(getApplication())
        _currentLanguage.value = languageManager.getLanguageDisplayName(languageCode)
    }

    fun onChangeIncrementClicked() {
        _showIncrementDialog.value = true
    }

    fun onIncrementDialogShown() {
        _showIncrementDialog.value = false
    }

    fun onChangeLanguageClicked() {
        _showLanguageDialog.value = true
    }

    fun onLanguageDialogShown() {
        _showLanguageDialog.value = false
    }

    fun updateJapaIncrement(increment: Int) {
        viewModelScope.launch {
            repository.setJapaIncrement(increment)
            _japaIncrement.value = increment
            _message.value = "Japa increment updated to $increment"
        }
    }

    fun updateLanguage(languageCode: String) {
        languageManager.setLanguage(getApplication(), languageCode)
        _currentLanguage.value = languageManager.getLanguageDisplayName(languageCode)
        _message.value = "Language changed successfully"
    }

    /** Copy picked image into app files and store local path only. */
    fun saveLocalProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            _uploading.value = true
            try {
                val path = withContext(Dispatchers.IO) {
                    val dest = File(getApplication<Application>().filesDir, "profile_photo.jpg")
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        dest.outputStream().use { output -> input.copyTo(output) }
                    } ?: throw IllegalStateException("Unable to read image")
                    dest.absolutePath
                }
                sharedPref.addToStore(Constants.PROFILE_PHOTO_PATH, path)
                _photoPath.value = path
                _message.value = getApplication<Application>().getString(R.string.photo_updated)
            } catch (e: Exception) {
                LogUtils.logException(e)
                _message.value = e.message
                    ?: getApplication<Application>().getString(R.string.photo_upload_failed)
            } finally {
                _uploading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            authRepository.signOut()
            _logoutSuccess.value = true
        }
    }

    fun currentRole(): UserRole = currentUser.role
}
