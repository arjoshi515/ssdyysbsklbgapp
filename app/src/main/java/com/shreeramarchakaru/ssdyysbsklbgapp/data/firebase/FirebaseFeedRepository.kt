package com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase

import com.google.firebase.database.FirebaseDatabase
import com.shreeramarchakaru.ssdyysbsklbgapp.data.drive.DriveUploadException
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Targeted RTDB writes for feed list items (`feeds/{roleId}/list/{index}`).
 */
class FirebaseFeedRepository(
    private val database: FirebaseDatabase = Rtdb.instance
) {

    /**
     * Patches [imgurl] and/or [summery] without replacing the whole feed item or list.
     */
    suspend fun updateFeedListItem(
        roleId: String,
        listIndex: Int,
        imgurl: String,
        summery: String
    ) = withContext(Dispatchers.IO) {
        val updates = mapOf<String, Any>(
            "imgurl" to imgurl,
            "summery" to summery
        )
        try {
            database.reference
                .child(FeedRepository.PATH_FEEDS)
                .child(roleId)
                .child("list")
                .child(listIndex.toString())
                .updateChildren(updates)
                .await()
        } catch (e: Exception) {
            LogUtils.logException(e)
            throw DriveUploadException.FirebaseWriteFailed(e)
        }
    }
}