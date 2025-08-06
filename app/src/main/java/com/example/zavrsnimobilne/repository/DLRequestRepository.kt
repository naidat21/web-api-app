package com.example.zavrsnimobilne.repository

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.annotation.RequiresPermission
import com.example.zavrsnimobilne.data.local.AppDatabase
import com.example.zavrsnimobilne.data.local.entity.DLRequestEntity
import com.example.zavrsnimobilne.data.model.request.DLRequest
import com.example.zavrsnimobilne.data.model.request.RequestBodyDL
import com.example.zavrsnimobilne.data.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException

class DLRequestRepository(private val context: Context) {

    private val dlRequestDao = AppDatabase.getDatabase(context).dlRequestDao()
    private val apiService = RetrofitInstance.api

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork ?: return false) ?: return false
        return network.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                network.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                network.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    // Helper funkcija za generisanje jedinstvenog ključa za DLRequestEntity
    private fun DLRequestEntity.getUniqueKey(): String =
        "${entity ?: ""}-${canton ?: ""}-${municipality ?: ""}-${institution ?: ""}-${year}-${month}"

    // Helper funkcija za generisanje jedinstvenog ključa za DLRequest (model)
    private fun DLRequest.getUniqueKey(): String =
        "${entity ?: ""}-${canton ?: ""}-${municipality ?: ""}-${institution ?: ""}-${year}-${month}"


    private fun DLRequest.toEntity(): DLRequestEntity {
        return DLRequestEntity(
            // id je autoGenerate, pa ga ne prosleđujemo ovde za novu instancu
            entity = entity,
            canton = canton,
            municipality = municipality,
            institution = institution,
            year = year,
            month = month,
            dateUpdate = dateUpdate,
            maleTotal = maleTotal,
            femaleTotal = femaleTotal,
            total = total
            // isFavorite će biti postavljen u refreshDLRequests ili toggleFavoriteDLRequest
        )
    }

    private fun DLRequestEntity.toDLRequest(): DLRequest {
        return DLRequest(
            entity = entity,
            canton = canton,
            municipality = municipality,
            institution = institution,
            year = year,
            month = month,
            dateUpdate = dateUpdate,
            maleTotal = maleTotal,
            femaleTotal = femaleTotal,
            total = total
            // Nema isFavorite u DLRequest, ali se može dodati ako ti treba na UI sloju
            // isFavorite = isFavorite // Ako dodaš isFavorite u DLRequest data klasu
        )
    }

    // Dobavljanje svih zahteva (uključujući favorite)
    fun getDLRequests(): Flow<List<DLRequest>> {
        return dlRequestDao.getAllRequestDl().map { entities ->
            entities.map { it.toDLRequest() }
        }
    }

    // Dobavljanje samo omiljenih zahteva
    fun getFavoriteDLRequests(): Flow<List<DLRequest>> {
        return dlRequestDao.getFavoriteRequestDl().map { entities ->
            entities.map { it.toDLRequest() }
        }
    }

    // Metoda za označavanje/skidanje favorita
    suspend fun toggleFavoriteDLRequest(request: DLRequest) {
        withContext(Dispatchers.IO) {
            val existingEntity = dlRequestDao.getDLRequestEntityByUniqueKeys(
                entity = request.entity,
                canton = request.canton,
                municipality = request.municipality,
                institution = request.institution,
                year = request.year,
                month = request.month
            )

            if (existingEntity != null) {
                val updatedEntity = existingEntity.copy(isFavorite = !existingEntity.isFavorite)
                dlRequestDao.updateDLRequestEntity(updatedEntity)
                Log.d("DLRequestRepository", "Favorit status ažuriran za: ${request.institution} - ${updatedEntity.isFavorite}")
            } else {
                val newEntity = request.toEntity().copy(isFavorite = true)
                dlRequestDao.insertAll(listOf(newEntity))
                Log.d("DLRequestRepository", "Novi zahtev dodan kao favorit: ${request.institution}")
            }
        }
    }


    suspend fun refreshDLRequests(onComplete: (Boolean) -> Unit) {
        if (!isNetworkAvailable()) {
            Log.d("DLRequestRepository", "Nema internet konekcije. Učitavanje iz keša.")
            onComplete(false)
            return
        }

        withContext(Dispatchers.IO) {
            try {
                val requestBody = RequestBodyDL(
                    updateDate = "2025-06-03",
                    entityId = 0,
                    cantonId = 0,
                    municipalityId = 0,
                    year = "2025",
                    month = "5"
                )
                val response = apiService.getRequestedDLCards(requestBody).execute()

                if (response.isSuccessful) {
                    val apiResponse = response.body()
                    val newDlRequestsFromApi = apiResponse?.result ?: emptyList()

                    val currentFavoriteEntities = dlRequestDao.getFavoriteRequestDl().first()
                    val favoriteUniqueKeys = currentFavoriteEntities.map { it.getUniqueKey() }.toSet()

                    val entitiesToUpsert = newDlRequestsFromApi.map { apiRequest ->
                        val isFavorite = favoriteUniqueKeys.contains(apiRequest.getUniqueKey())
                        apiRequest.toEntity().copy(isFavorite = isFavorite)
                    }

                    dlRequestDao.deleteAllNonFavoritesRequestDl()

                    dlRequestDao.insertAll(entitiesToUpsert)

                    val currentApiUniqueKeys = newDlRequestsFromApi.map { it.getUniqueKey() }.toSet()
                    val favoritesToReInsert = currentFavoriteEntities.filter { it.getUniqueKey() !in currentApiUniqueKeys }

                    if (favoritesToReInsert.isNotEmpty()) {
                        dlRequestDao.insertAll(favoritesToReInsert)
                        Log.d("DLRequestRepository", "Re-inserted ${favoritesToReInsert.size} favorite requests not found in latest API response.")
                    }

                    onComplete(true)
                    Log.d("DLRequestRepository", "Podaci uspješno osvježeni i keširani, favoriti sačuvani.")

                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("DLRequestRepository", "API Error: ${response.code()} ${response.message()}. Error body: $errorBody")
                    onComplete(false)
                }
            } catch (e: IOException) {
                Log.e("DLRequestRepository", "Network Error: ${e.message}", e)
                onComplete(false)
            } catch (e: Exception) {
                Log.e("DLRequestRepository", "Parsing or DB Error: ${e.message}", e)
                onComplete(false)
            }
        }
    }
}