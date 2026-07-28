package com.shreeramarchakaru.gysrayarmattapp.data.firebase

import com.google.firebase.database.FirebaseDatabase

/**
 * Realtime Database for this project lives in asia-southeast1.
 * Default [FirebaseDatabase.getInstance] misses that host when
 * `google-services.json` has no `firebase_url`.
 */
object Rtdb {

    const val DATABASE_URL =
        "https://com-shreeramarchakaru-gysrmapp-default-rtdb.asia-southeast1.firebasedatabase.app"

    val instance: FirebaseDatabase by lazy {
        FirebaseDatabase.getInstance(DATABASE_URL)
    }
}
