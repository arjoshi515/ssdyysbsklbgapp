package com.shreeramarchakaru.ssdyysbsklbgapp.data.drive

import android.content.Context
import com.shreeramarchakaru.ssdyysbsklbgapp.R

fun DriveUploadException.displayMessage(context: Context): String = when (this) {
    is DriveUploadException.UserNotSignedIn ->
        context.getString(R.string.drive_upload_error_not_signed_in)
    is DriveUploadException.GoogleAccountRequired ->
        context.getString(R.string.drive_upload_error_google_account)
    is DriveUploadException.OAuthTokenFailed ->
        context.getString(R.string.drive_upload_error_oauth)
    is DriveUploadException.ImageOpenFailed ->
        context.getString(R.string.drive_upload_error_image_open)
    is DriveUploadException.UploadFailed ->
        context.getString(R.string.drive_upload_error_upload)
    is DriveUploadException.PermissionFailed ->
        context.getString(R.string.drive_upload_error_permission)
    is DriveUploadException.FirebaseWriteFailed ->
        context.getString(R.string.drive_upload_error_firebase)
}