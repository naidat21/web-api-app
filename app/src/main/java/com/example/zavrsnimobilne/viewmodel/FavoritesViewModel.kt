package com.example.zavrsnimobilne.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zavrsnimobilne.data.model.issued.DLCard
import com.example.zavrsnimobilne.data.model.request.DLRequest
import com.example.zavrsnimobilne.repository.DLIssuedRepository
import com.example.zavrsnimobilne.repository.DLRequestRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val issuedRepository = DLIssuedRepository(application.applicationContext)
    private val requestRepository = DLRequestRepository(application.applicationContext)


    val favoriteIssuedCards: StateFlow<List<DLCard>> =
        issuedRepository.getFavoriteIssuedCards().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteDLRequests: StateFlow<List<DLRequest>> =
        requestRepository.getFavoriteDLRequests().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleFavoriteIssuedCard(card: DLCard) {
        viewModelScope.launch {
            issuedRepository.toggleFavoriteIssuedCard(card)
        }
    }

    fun toggleFavoriteDLRequest(request: DLRequest) {
        viewModelScope.launch {
            requestRepository.toggleFavoriteDLRequest(request)
        }
    }
}