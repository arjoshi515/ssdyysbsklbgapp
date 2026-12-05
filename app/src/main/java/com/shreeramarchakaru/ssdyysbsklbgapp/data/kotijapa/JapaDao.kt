package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * DAO for [ParticipantJapaEntity] (Koti Nama Japa Yagna 2026).
 * Named JapaDao per feature module; distinct from mantra [com.shreeramarchakaru.ssdyysbsklbgapp.data.database.JapaDao].
 */
@Dao
interface JapaDao {

    @Upsert
    suspend fun upsert(participant: ParticipantJapaEntity)

    @Upsert
    suspend fun upsertAll(participants: List<ParticipantJapaEntity>)

    @Query("SELECT * FROM participants_japa ORDER BY regNo ASC")
    fun getAll(): Flow<List<ParticipantJapaEntity>>

    @Query(
        """
        SELECT * FROM participants_japa
        WHERE :query = ''
           OR regNo LIKE '%' || :query || '%'
           OR name LIKE '%' || :query || '%'
           OR nameEn LIKE '%' || :query || '%'
           OR IFNULL(area, '') LIKE '%' || :query || '%'
           OR IFNULL(phoneNuEmber, '') LIKE '%' || :query || '%'
        ORDER BY regNo ASC
        """
    )
    fun search(query: String): Flow<List<ParticipantJapaEntity>>

    @Query("SELECT COALESCE(SUM(total), 0) FROM participants_japa")
    fun getGrandTotal(): Flow<Int>

    @Query("SELECT * FROM participants_japa WHERE regNo = :regNo LIMIT 1")
    suspend fun getByRegNo(regNo: String): ParticipantJapaEntity?

    @Query("SELECT * FROM participants_japa ORDER BY regNo ASC")
    suspend fun getAllOnce(): List<ParticipantJapaEntity>

    @Query(
        """
        SELECT * FROM participants_japa
        WHERE REPLACE(REPLACE(REPLACE(IFNULL(phoneNuEmber, ''), ' ', ''), '-', ''), '+', '') LIKE '%' || :digits || '%'
        LIMIT 1
        """
    )
    suspend fun findByPhoneDigits(digits: String): ParticipantJapaEntity?

    @Query("SELECT MAX(CAST(regNo AS INTEGER)) FROM participants_japa")
    suspend fun maxRegNoNumeric(): Int?
}