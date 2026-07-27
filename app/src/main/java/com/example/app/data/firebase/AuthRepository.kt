package com.example.app.data.firebase

import android.content.Context
import com.example.app.data.models.firebase.AppUser
import com.example.app.data.models.firebase.UserRole
import com.example.app.utils.LogUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Firebase Auth + Firestore role document.
 * Guest = no signed-in user (or failed role fetch → GUEST).
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    fun currentFirebaseUser(): FirebaseUser? = auth.currentUser

    fun isLoggedIn(): Boolean = auth.currentUser != null

    suspend fun getCurrentAppUser(): AppUser {
        val user = auth.currentUser ?: return AppUser(role = UserRole.GUEST)
        return try {
            val snap = firestore.collection(USERS).document(user.uid).get().await()
            val role = UserRole.from(snap.getString(FIELD_ROLE))
            AppUser(
                uid = user.uid,
                displayName = snap.getString(FIELD_NAME) ?: user.displayName.orEmpty(),
                email = snap.getString(FIELD_EMAIL) ?: user.email.orEmpty(),
                phone = snap.getString(FIELD_PHONE) ?: user.phoneNumber.orEmpty(),
                role = role,
                photoUrl = snap.getString(FIELD_PHOTO) ?: user.photoUrl?.toString().orEmpty()
            )
        } catch (e: Exception) {
            LogUtils.logException(e)
            AppUser(
                uid = user.uid,
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty(),
                phone = user.phoneNumber.orEmpty(),
                role = UserRole.USER
            )
        }
    }

    suspend fun signInWithEmail(email: String, password: String): AppUser {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val user = result.user ?: throw IllegalStateException("Sign-in failed")
        ensureUserDocument(user)
        return getCurrentAppUser()
    }

    suspend fun registerWithEmail(
        email: String,
        password: String,
        displayName: String,
        role: UserRole = UserRole.USER
    ): AppUser {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user ?: throw IllegalStateException("Registration failed")
        firestore.collection(USERS).document(user.uid).set(
            mapOf(
                FIELD_NAME to displayName,
                FIELD_EMAIL to email,
                FIELD_ROLE to role.claimValue,
                FIELD_PHONE to "",
                FIELD_PHOTO to ""
            )
        ).await()
        return getCurrentAppUser()
    }

    suspend fun signOut() {
        auth.signOut()
    }

    private suspend fun ensureUserDocument(user: FirebaseUser) {
        val ref = firestore.collection(USERS).document(user.uid)
        val snap = ref.get().await()
        if (!snap.exists()) {
            ref.set(
                mapOf(
                    FIELD_NAME to (user.displayName ?: ""),
                    FIELD_EMAIL to (user.email ?: ""),
                    FIELD_ROLE to UserRole.USER.claimValue,
                    FIELD_PHONE to (user.phoneNumber ?: ""),
                    FIELD_PHOTO to (user.photoUrl?.toString() ?: "")
                )
            ).await()
        }
    }

    companion object {
        const val USERS = "users"
        const val FIELD_ROLE = "role"
        const val FIELD_NAME = "displayName"
        const val FIELD_EMAIL = "email"
        const val FIELD_PHONE = "phone"
        const val FIELD_PHOTO = "photoUrl"

        @Volatile
        private var instance: AuthRepository? = null

        fun getInstance(@Suppress("UNUSED_PARAMETER") context: Context? = null): AuthRepository {
            return instance ?: synchronized(this) {
                instance ?: AuthRepository().also { instance = it }
            }
        }
    }
}
