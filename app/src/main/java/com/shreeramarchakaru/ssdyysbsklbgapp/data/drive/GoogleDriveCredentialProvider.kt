package com.shreeramarchakaru.ssdyysbsklbgapp.data.drive

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.services.drive.DriveScopes

/**
 * Supplies [GoogleAccountCredential] for Drive REST API using the device Google account
 * (OAuth user consent — not a service account).
 */
class GoogleDriveCredentialProvider(private val context: Context) {

    private val credential: GoogleAccountCredential = GoogleAccountCredential.usingOAuth2(
        context,
        listOf(DriveScopes.DRIVE_FILE)
    )

    fun signInClient(): GoogleSignInClient {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(Scope(DriveScopes.DRIVE_FILE))
            .build()
        return GoogleSignIn.getClient(context, options)
    }

    fun hasDrivePermission(): Boolean {
        val account = GoogleSignIn.getLastSignedInAccount(context) ?: return false
        return GoogleSignIn.hasPermissions(account, Scope(DriveScopes.DRIVE_FILE))
    }

    fun applyGoogleAccount(account: GoogleSignInAccount) {
        credential.selectedAccount = account.account
    }

    fun credentialForDrive(): GoogleAccountCredential {
        if (!hasDrivePermission()) {
            throw DriveUploadException.GoogleAccountRequired()
        }
        val account = GoogleSignIn.getLastSignedInAccount(context)
            ?: throw DriveUploadException.GoogleAccountRequired()
        credential.selectedAccount = account.account
        return credential
    }
}