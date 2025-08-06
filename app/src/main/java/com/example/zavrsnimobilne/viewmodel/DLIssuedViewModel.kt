package com.example.zavrsnimobilne.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.zavrsnimobilne.data.model.issued.DLCard
import com.example.zavrsnimobilne.repository.DLIssuedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.content.Intent
import androidx.core.content.ContextCompat
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.SharingStarted

class DLIssuedViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = DLIssuedRepository(application.applicationContext)

    private val SEARCH_TEXT_KEY = "searchText"
    private val SORT_CRITERIA_KEY = "sortCriteria"

    private val _allDlCards = repository.getIssuedCards()

    private val _searchText = savedStateHandle.getStateFlow(SEARCH_TEXT_KEY, "")
    val searchText: StateFlow<String> = _searchText

    private val _sortCriteria = savedStateHandle.getStateFlow(SORT_CRITERIA_KEY, SortCriteria.NONE)
    val sortCriteria: StateFlow<SortCriteria> = _sortCriteria

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    val dlCards: StateFlow<List<DLCard>> = combine(
        _allDlCards,
        _searchText,
        _sortCriteria
    ) { cards, text, criteria ->
        val filtered = filterCards(cards, text)
        sortCards(filtered, criteria)
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val chartDataByEntity: StateFlow<Map<String, Int>> = dlCards
        .map { dlCardsList ->
            dlCardsList
                .filter { it.entity != null }
                .groupBy { it.entity!! }
                .mapValues { entry -> entry.value.sumOf { it.total } }
                .toSortedMap()
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyMap()
        )


    private val connectivityManager = getApplication<Application>().applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            super.onAvailable(network)
            Log.d("DLIssuedViewModel", "Internet konekcija dostupna. Pokrecem refresh...")
            refreshCards(true)
        }

        override fun onLost(network: Network) {
            super.onLost(network)
            Log.d("DLIssuedViewModel", "Internet konekcija izgubljena.")
        }
    }

    init {
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
        refreshCards(true)
    }

    fun refreshCards(silent: Boolean = false) {
        viewModelScope.launch {
            _isRefreshing.value = true
            repository.refreshIssuedCards { success ->
                _isRefreshing.value = false
                if (!success) {
                    _userMessage.value = "Nema internet konekcije. Podaci iz keša."
                } else if (success && !silent) {
                    _userMessage.value = "Podaci su osvježeni."
                }
            }
        }
    }

    fun onSearchTextChange(text: String) {
        savedStateHandle[SEARCH_TEXT_KEY] = text
    }

    fun onSortCriteriaChange(criteria: SortCriteria) {
        savedStateHandle[SORT_CRITERIA_KEY] = criteria
    }

    fun toggleFavoriteCard(card: DLCard) {
        viewModelScope.launch {
            repository.toggleFavoriteIssuedCard(card)
        }
    }

    fun shareContent(text: String, subject: String = "Informacije o izdatim vozačkim dozvolama") {
        val context = getApplication<Application>().applicationContext

        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            type = "text/plain"
        }

        val shareIntent = Intent.createChooser(sendIntent, null).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        ContextCompat.startActivity(context, shareIntent, null)
    }


    private fun filterCards(cards: List<DLCard>, searchText: String): List<DLCard> {
        if (searchText.isBlank()) {
            return cards
        }
        val lowerCaseSearchText = searchText.lowercase()
        return cards.filter { card ->
            (card.entity?.lowercase()?.contains(lowerCaseSearchText) ?: false) ||
                    (card.canton?.lowercase()?.contains(lowerCaseSearchText) ?: false) ||
                    (card.municipality?.lowercase()?.contains(lowerCaseSearchText) ?: false) ||
                    (card.institution?.lowercase()?.contains(lowerCaseSearchText) ?: false) ||
                    card.year.toString().contains(lowerCaseSearchText) ||
                    card.month.toString().contains(lowerCaseSearchText)
        }
    }

    private fun sortCards(cards: List<DLCard>, criteria: SortCriteria): List<DLCard> {
        return when (criteria) {
            SortCriteria.NONE -> cards
            SortCriteria.INSTITUTION_ASC -> cards.sortedBy { it.institution }
            SortCriteria.INSTITUTION_DESC -> cards.sortedByDescending { it.institution }
            SortCriteria.TOTAL_ASC -> cards.sortedBy { it.total }
            SortCriteria.TOTAL_DESC -> cards.sortedByDescending { it.total }
            SortCriteria.YEAR_ASC -> cards.sortedBy { it.year }
            SortCriteria.YEAR_DESC -> cards.sortedByDescending { it.year }
        }
    }

    fun userMessageShown() {
        _userMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        connectivityManager.unregisterNetworkCallback(networkCallback)
        Log.d("DLIssuedViewModel", "Network callback un-registrovan.")
    }
}