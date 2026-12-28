package com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.shreeramarchakaru.ssdyysbsklbgapp.data.drive.DriveImageUploader
import com.shreeramarchakaru.ssdyysbsklbgapp.data.drive.DriveUploadException
import com.shreeramarchakaru.ssdyysbsklbgapp.data.drive.GoogleDriveCredentialProvider
import com.shreeramarchakaru.ssdyysbsklbgapp.data.drive.displayMessage
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.AuthRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.FirebaseFeedRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.launch

class AdminFeedImageUploadViewModel(application: Application) : AndroidViewModel(application) {

    private val uploader = DriveImageUploader(application)
    private val feedRepository = FirebaseFeedRepository()
    private val driveCredential = GoogleDriveCredentialProvider(application)
    private val authRepository = AuthRepository.getInstance(application)

    private val _selectedImageUri = MutableLiveData<Uri?>()
    val selectedImageUri: LiveData<Uri?> = _selectedImageUri

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _uploadedUrl = MutableLiveData<String?>()
    val uploadedUrl: LiveData<String?> = _uploadedUrl

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _requestGoogleSignIn = MutableLiveData(false)
    val requestGoogleSignIn: LiveData<Boolean> = _requestGoogleSignIn

    private var pendingUpload: PendingUpload? = null

    private data class PendingUpload(
        val uri: Uri,
        val summary: String,
        val roleId: String,
        val listIndex: Int
    )

    fun onImageSelected(uri: Uri) {
        _selectedImageUri.value = uri
        _errorMessage.value = null
        _uploadedUrl.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun onGoogleSignInSuccess(account: GoogleSignInAccount) {
        driveCredential.applyGoogleAccount(account)
        _requestGoogleSignIn.value = false
        pendingUpload?.let { pending ->
            pendingUpload = null
            uploadAndSaveToFirebase(
                pending.uri,
                pending.summary,
                pending.roleId,
                pending.listIndex
            )
        }
    }

    fun onGoogleSignInCancelled() {
        _requestGoogleSignIn.value = false
        pendingUpload = null
        _isLoading.value = false
        _errorMessage.value =
            DriveUploadException.GoogleAccountRequired().displayMessage(getApplication())
    }

    fun uploadAndSaveToFirebase(
        imageUri: Uri,
        summary: String,
        roleId: String,
        listIndex: Int
    ) {
        _errorMessage.value = null
        _uploadedUrl.value = null
        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (!authRepository.isLoggedIn()) {
                    throw DriveUploadException.UserNotSignedIn()
                }
                if (!driveCredential.hasDrivePermission()) {
                    pendingUpload = PendingUpload(imageUri, summary, roleId, listIndex)
                    _requestGoogleSignIn.value = true
                    return@launch
                }
                val publicUrl = uploader.uploadPublicImage(imageUri)
                feedRepository.updateFeedListItem(
                    roleId = roleId,
                    listIndex = listIndex,
                    imgurl = publicUrl,
                    summery = summary.trim()
                )
                _uploadedUrl.value = publicUrl
            } catch (e: DriveUploadException) {
                _errorMessage.value = e.displayMessage(getApplication())
            } catch (e: Exception) {
                LogUtils.logException(e)
                _errorMessage.value =
                    DriveUploadException.UploadFailed(e).displayMessage(getApplication())
            } finally {
                if (_requestGoogleSignIn.value != true) {
                    _isLoading.value = false
                }
            }
        }
    }
}