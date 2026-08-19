package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.shreeramarchakaru.gysrayarmattapp.common.SharedPref
import com.shreeramarchakaru.gysrayarmattapp.constants.Constants
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.AppUser
import com.shreeramarchakaru.gysrayarmattapp.data.models.firebase.UserRole
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils
import kotlinx.coroutines.tasks.await

/**
 * Firebase Auth (email/password) + RTDB user profile at [users/{uid}].
 * New accounts default to [UserRole.USER]; Super Admin assigns roles later.
 */
class AuthRepository(
    private val context: Context,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val database: FirebaseDatabase = Rtdb.instance
) {

    fun currentFirebaseUser(): FirebaseUser? = auth.currentUser

    fun isLoggedIn(): Boolean = auth.currentUser != null

    suspend fun getCurrentAppUser(): AppUser {
        val user = auth.currentUser ?: return AppUser(role = UserRole.GUEST)
        return loadUser(user.uid) ?: AppUser(
            uid = user.uid,
            displayName = user.displayName.orEmpty(),
            email = user.email.orEmpty(),
            role = UserRole.USER
        )
    }

    suspend fun loadUser(uid: String): AppUser? {
        return try {
            val snap = database.reference.child(USERS).child(uid).get().await()
            if (!snap.exists()) return null
            snap.toAppUser(uid)
        } catch (e: Exception) {
            LogUtils.logException(e)
            null
        }
    }

    suspend fun listUsers(): List<AppUser> = try {
        val snap = database.reference.child(USERS).get().await()
        snap.children.mapNotNull { child ->
            child.key?.let { child.toAppUser(it) }
        }.sortedBy { it.displayName.ifBlank { it.email } }
    } catch (e: Exception) {
        LogUtils.logException(e)
        emptyList()
    }

    suspend fun signInWithEmail(email: String, password: String): AppUser {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: throw IllegalStateException("Sign-in failed")
        ensureUserDocument(user, displayName = user.displayName.orEmpty())
        val appUser = getCurrentAppUser()
        persistLocalIdentity(appUser)
        FcmTokenStore.syncToRealtimeDb(context)
        return appUser
    }

    /** Self-register → role defaults to USER until Super Admin changes it. */
    suspend fun registerWithEmail(
        email: String,
        password: String,
        displayName: String,
        phone: String = ""
    ): AppUser {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: throw IllegalStateException("Registration failed")
        writeUserProfile(
            uid = user.uid,
            displayName = displayName,
            email = email.trim(),
            phone = phone,
            role = UserRole.USER,
            roleid = DEFAULT_ROLE_ID
        )
        val appUser = getCurrentAppUser()
        persistLocalIdentity(appUser)
        FcmTokenStore.syncToRealtimeDb(context)
        return appUser
    }

    /**
     * Super Admin creates another account without signing out.
     * Uses a secondary [FirebaseApp] Auth instance.
     */
    suspend fun createUserAsAdmin(
        email: String,
        password: String,
        displayName: String,
        role: UserRole,
        phone: String = "",
        roleid: String = DEFAULT_ROLE_ID
    ): String {
        val secondary = secondaryAuth()
        try {
            val result = secondary.createUserWithEmailAndPassword(email.trim(), password).await()
            val uid = result.user?.uid ?: throw IllegalStateException("Create user failed")
            writeUserProfile(uid, displayName, email.trim(), phone, role, roleid)
            secondary.signOut()
            return uid
        } catch (e: Exception) {
            secondary.signOut()
            throw e
        }
    }

    suspend fun updateUserRole(uid: String, role: UserRole, roleid: String? = null) {
        val updates = mutableMapOf<String, Any>(FIELD_ROLE to role.claimValue)
        if (roleid != null) updates[FIELD_ROLE_ID] = roleid
        database.reference.child(USERS).child(uid).updateChildren(updates).await()
    }

    suspend fun updatePhotoUrl(uid: String, photoUrl: String) {
        database.reference.child(USERS).child(uid).child(FIELD_PHOTO).setValue(photoUrl).await()
    }

    suspend fun updatePhone(uid: String, phone: String) {
        database.reference.child(USERS).child(uid).child(FIELD_PHONE).setValue(phone).await()
        SharedPref.getInstance(context).addToStore(Constants.PROFILE_MOBILE, phone)
    }

    suspend fun updateUserProfile(
        uid: String,
        displayName: String,
        phone: String,
        role: UserRole,
        roleid: String
    ) {
        writeUserProfile(
            uid = uid,
            displayName = displayName,
            email = loadUser(uid)?.email.orEmpty(),
            phone = phone,
            role = role,
            roleid = roleid
        )
    }

    suspend fun signOut() {
        auth.signOut()
        SharedPref.getInstance(context).apply {
            removeValue(Constants.USER_ID)
            removeValue(Constants.ROLE_ID)
            removeValue(Constants.PROFILE_NAME)
            removeValue(Constants.PROFILE_MOBILE)
        }
    }

    private suspend fun ensureUserDocument(user: FirebaseUser, displayName: String) {
        val ref = database.reference.child(USERS).child(user.uid)
        val snap = ref.get().await()
        if (!snap.exists()) {
            writeUserProfile(
                uid = user.uid,
                displayName = displayName.ifBlank { user.displayName.orEmpty() },
                email = user.email.orEmpty(),
                phone = user.phoneNumber.orEmpty(),
                role = UserRole.USER,
                roleid = DEFAULT_ROLE_ID
            )
        }
    }

    private suspend fun writeUserProfile(
        uid: String,
        displayName: String,
        email: String,
        phone: String,
        role: UserRole,
        roleid: String
    ) {
        database.reference.child(USERS).child(uid).setValue(
            mapOf(
                FIELD_NAME to displayName,
                FIELD_EMAIL to email,
                FIELD_PHONE to phone,
                FIELD_ROLE to role.claimValue,
                FIELD_ROLE_ID to roleid,
                FIELD_PHOTO to ""
            )
        ).await()
    }

    private fun persistLocalIdentity(user: AppUser) {
        UserIdentity.save(context, user.uid, user.roleid)
        SharedPref.getInstance(context).apply {
            addToStore(Constants.PROFILE_NAME, user.displayName)
            addToStore(Constants.PROFILE_MOBILE, user.phone)
        }
    }

    private fun DataSnapshot.toAppUser(uid: String): AppUser {
        return AppUser(
            uid = uid,
            displayName = child(FIELD_NAME).getValue(String::class.java).orEmpty(),
            email = child(FIELD_EMAIL).getValue(String::class.java).orEmpty(),
            phone = child(FIELD_PHONE).getValue(String::class.java).orEmpty(),
            role = UserRole.from(child(FIELD_ROLE).getValue(String::class.java)),
            roleid = child(FIELD_ROLE_ID).getValue(String::class.java) ?: DEFAULT_ROLE_ID,
            photoUrl = child(FIELD_PHOTO).getValue(String::class.java).orEmpty()
        )
    }

    private fun secondaryAuth(): FirebaseAuth {
        val name = "adminCreateUser"
        val app = try {
            FirebaseApp.getInstance(name)
        } catch (_: IllegalStateException) {
            val options = FirebaseApp.getInstance().options
            FirebaseApp.initializeApp(context, options, name)
                ?: throw IllegalStateException("Secondary FirebaseApp failed")
        }
        return FirebaseAuth.getInstance(app)
    }

    companion object {
        const val USERS = "users"
        const val FIELD_ROLE = "role"
        const val FIELD_ROLE_ID = "roleid"
        const val FIELD_NAME = "displayName"
        const val FIELD_EMAIL = "email"
        const val FIELD_PHONE = "phone"
        const val FIELD_PHOTO = "photoUrl"
        const val DEFAULT_ROLE_ID = "732"

        @Volatile
        private var instance: AuthRepository? = null

        fun getInstance(context: Context): AuthRepository {
            return instance ?: synchronized(this) {
                instance ?: AuthRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
