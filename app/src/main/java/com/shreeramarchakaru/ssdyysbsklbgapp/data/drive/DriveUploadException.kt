package com.shreeramarchakaru.ssdyysbsklbgapp.data.drive

/**
 * Typed failures for Drive image upload + Firebase feed patch.
 * [userMessage] is safe to show in UI (no tokens or PII).
 */
sealed class DriveUploadException(
    message: String,
    val userMessage: String = message,
    cause: Throwable? = null
) : Exception(message, cause) {

    class UserNotSignedIn :
        DriveUploadException("Firebase user not signed in")

    class GoogleAccountRequired :
        DriveUploadException("Google account required for Drive upload")

    class OAuthTokenFailed(cause: Throwable?) :
        DriveUploadException(
            "OAuth token missing or expired",
            cause = cause
        )

    class ImageOpenFailed(cause: Throwable? = null) :
        DriveUploadException("Image cannot be opened", cause = cause)

    class UploadFailed(cause: Throwable?) :
        DriveUploadException("Drive upload failed", cause = cause)

    class PermissionFailed(cause: Throwable?) :
        DriveUploadException("Could not make file public on Drive", cause = cause)

    class FirebaseWriteFailed(cause: Throwable?) :
        DriveUploadException("Firebase update failed", cause = cause)
}