package com.example.zavrsnimobilne.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update // Dodato
import com.example.zavrsnimobilne.data.local.entity.DLRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DLRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(requests: List<DLRequestEntity>)

    @Update
    suspend fun updateDLRequestEntity(entity: DLRequestEntity)

    @Query("SELECT * FROM request_dl")
    fun getAllRequestDl(): Flow<List<DLRequestEntity>>

    @Query("SELECT * FROM request_dl WHERE isFavorite = 1")
    fun getFavoriteRequestDl(): Flow<List<DLRequestEntity>>

    @Query("SELECT * FROM request_dl WHERE entity = :entity AND canton = :canton AND municipality = :municipality AND institution = :institution AND year = :year AND month = :month LIMIT 1")
    suspend fun getDLRequestEntityByUniqueKeys(
        entity: String?,
        canton: String?,
        municipality: String?,
        institution: String?,
        year: Int,
        month: Int
    ): DLRequestEntity?

    @Query("DELETE FROM request_dl WHERE isFavorite = 0")
    suspend fun deleteAllNonFavoritesRequestDl()

    @Query("DELETE FROM request_dl")
    suspend fun deleteAllRequestDl()
}