package com.example.zavrsnimobilne.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update // Dodato
import com.example.zavrsnimobilne.data.local.entity.DLIssuedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DLIssuedDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cards: List<DLIssuedEntity>)

    @Update
    suspend fun updateDLIssuedEntity(entity: DLIssuedEntity)

    @Query("SELECT * FROM issued_dl_cards")
    fun getAllIssuedDl(): Flow<List<DLIssuedEntity>>

    @Query("SELECT * FROM issued_dl_cards WHERE isFavorite = 1")
    fun getFavoriteIssuedDl(): Flow<List<DLIssuedEntity>>

    @Query("SELECT * FROM issued_dl_cards WHERE entity = :entity AND canton = :canton AND municipality = :municipality AND institution = :institution AND year = :year AND month = :month LIMIT 1")
    suspend fun getDLIssuedEntityByUniqueKeys(
        entity: String?,
        canton: String?,
        municipality: String?,
        institution: String?,
        year: Int,
        month: Int
    ): DLIssuedEntity?

    @Query("DELETE FROM issued_dl_cards WHERE isFavorite = 0")
    suspend fun deleteAllNonFavoritesIssuedDl()

    @Query("DELETE FROM issued_dl_cards")
    suspend fun deleteAllIssuedDl()
}