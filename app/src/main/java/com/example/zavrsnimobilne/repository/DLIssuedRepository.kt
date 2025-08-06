package com.example.zavrsnimobilne.repository

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.annotation.RequiresPermission
import com.example.zavrsnimobilne.data.local.AppDatabase
import com.example.zavrsnimobilne.data.local.entity.DLIssuedEntity
import com.example.zavrsnimobilne.data.model.issued.DLCard
import com.example.zavrsnimobilne.data.model.issued.IssuedDLRequest
import com.example.zavrsnimobilne.data.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

class DLIssuedRepository(private val context: Context) {

    private val dlIssuedDao = AppDatabase.getDatabase(context).dlIssuedDao()
    private val apiService = RetrofitInstance.api

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork ?: return false) ?: return false
        return network.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                network.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                network.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    // Helper funkcija za generisanje jedinstvenog ključa za DLIssuedEntity
    private fun DLIssuedEntity.getUniqueKey(): String =
        "${entity ?: ""}-${canton ?: ""}-${municipality ?: ""}-${institution ?: ""}-${year}-${month}"

    // Helper funkcija za generisanje jedinstvenog ključa za DLCard
    private fun DLCard.getUniqueKey(): String =
        "${entity ?: ""}-${canton ?: ""}-${municipality ?: ""}-${institution ?: ""}-${year}-${month}"


    private fun DLCard.toEntity(): DLIssuedEntity {
         return DLIssuedEntity(
            entity = entity,
            canton = canton,
            municipality = municipality,
            institution = institution,
            year = year,
            month = month,
            dateUpdate = dateUpdate,
            issuedFirstTimeMaleTotal = issuedFirstTimeMaleTotal,
            replacedMaleTotal = replacedMaleTotal,
            issuedFirstTimeFemaleTotal = issuedFirstTimeFemaleTotal,
            replacedFemaleTotal = replacedFemaleTotal,
            total = total
        )
    }

    private fun DLIssuedEntity.toDLCard(): DLCard {
        return DLCard(
            entity = entity,
            canton = canton,
            municipality = municipality,
            institution = institution,
            year = year,
            month = month,
            dateUpdate = dateUpdate,
            issuedFirstTimeMaleTotal = issuedFirstTimeMaleTotal,
            replacedMaleTotal = replacedMaleTotal,
            issuedFirstTimeFemaleTotal = issuedFirstTimeFemaleTotal,
            replacedFemaleTotal = replacedFemaleTotal,
            total = total
            )
    }

    fun getIssuedCards(): Flow<List<DLCard>> {
        return dlIssuedDao.getAllIssuedDl().map { entities ->
            entities.map { it.toDLCard() }
        }
    }

    fun getFavoriteIssuedCards(): Flow<List<DLCard>> {
        return dlIssuedDao.getFavoriteIssuedDl().map { entities ->
            entities.map { it.toDLCard() }
        }
    }

    // Metoda za označavanje/skidanje favorita
    suspend fun toggleFavoriteIssuedCard(card: DLCard) {
        withContext(Dispatchers.IO) {
            val existingEntity = dlIssuedDao.getDLIssuedEntityByUniqueKeys(
                entity = card.entity,
                canton = card.canton,
                municipality = card.municipality,
                institution = card.institution,
                year = card.year,
                month = card.month
            )

            if (existingEntity != null) {
                val updatedEntity = existingEntity.copy(isFavorite = !existingEntity.isFavorite)
                dlIssuedDao.updateDLIssuedEntity(updatedEntity)
                Log.d("DLIssuedRepository", "Favorit status ažuriran za: ${card.institution} - ${updatedEntity.isFavorite}")
            } else {
                val newEntity = card.toEntity().copy(isFavorite = true)
                dlIssuedDao.insertAll(listOf(newEntity))
                Log.d("DLIssuedRepository", "Nova kartica dodana kao favorit: ${card.institution}")
            }
        }
    }

    suspend fun refreshIssuedCards(onComplete: (Boolean) -> Unit) {
        if (!isNetworkAvailable()) {
            Log.d("DLIssuedRepository", "Nema internet konekcije. Učitavanje iz keša.")
            onComplete(false)
            return
        }

        withContext(Dispatchers.IO) {
            try {
                val requestBody = IssuedDLRequest()
                val response = apiService.getIssuedDLCards(requestBody).execute()

                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    val newDlCardsFromApi = apiResponse?.result ?: emptyList()

                    val currentFavoriteEntities = dlIssuedDao.getFavoriteIssuedDl().first() // .first() da dobiješ trenutnu listu iz Flow-a
                    val favoriteUniqueKeys = currentFavoriteEntities.map { it.getUniqueKey() }.toSet()

                    val entitiesToUpsert = newDlCardsFromApi.map { apiCard ->
                        val isFavorite = favoriteUniqueKeys.contains(apiCard.getUniqueKey())
                        apiCard.toEntity().copy(isFavorite = isFavorite)
                    }

                     dlIssuedDao.deleteAllNonFavoritesIssuedDl()

                     dlIssuedDao.insertAll(entitiesToUpsert)

                      val currentApiUniqueKeys = newDlCardsFromApi.map { it.getUniqueKey() }.toSet()
                    val favoritesToReInsert = currentFavoriteEntities.filter { it.getUniqueKey() !in currentApiUniqueKeys }

                    if (favoritesToReInsert.isNotEmpty()) {
                        dlIssuedDao.insertAll(favoritesToReInsert)
                        Log.d("DLIssuedRepository", "Re-inserted ${favoritesToReInsert.size} favorite cards not found in latest API response.")
                    }

                    onComplete(true)
                    Log.d("DLIssuedRepository", "Podaci uspješno osvježeni i keširani, favoriti sačuvani.")

                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("DLIssuedRepository", "API Error: ${response.code()} ${response.message()}. Error body: $errorBody")
                    onComplete(false)
                }
            } catch (e: IOException) {
                Log.e("DLIssuedRepository", "Network Error: ${e.message}", e)
                onComplete(false)
            } catch (e: Exception) {
                Log.e("DLIssuedRepository", "Parsing or DB Error: ${e.message}", e)
                onComplete(false)
            }
        }
    }
}