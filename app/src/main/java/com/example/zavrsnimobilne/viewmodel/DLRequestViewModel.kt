package com.example.zavrsnimobilne.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle // <-- Dodato
import androidx.lifecycle.viewModelScope
import com.example.zavrsnimobilne.data.model.request.DLRequest
import com.example.zavrsnimobilne.repository.DLRequestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow // Dodato
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.content.Intent
import androidx.core.content.ContextCompat
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK

class DLRequestViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val repository = DLRequestRepository(application.applicationContext)

    private val SEARCH_TEXT_KEY = "searchText"
    private val SORT_CRITERIA_KEY = "sortCriteria"

    private val _allDlRequests = repository.getDLRequests()

    private val _searchText = savedStateHandle.getStateFlow(SEARCH_TEXT_KEY, "")
    val searchText: StateFlow<String> = _searchText

    private val _sortCriteria = savedStateHandle.getStateFlow(SORT_CRITERIA_KEY, SortCriteria.NONE)
    val sortCriteria: StateFlow<SortCriteria> = _sortCriteria

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    val dlRequests: StateFlow<List<DLRequest>> = _allDlRequests
        .combine(_searchText) { requests, text ->
            filterRequests(requests, text)
        }
        .combine(_sortCriteria) { filteredRequests, criteria ->
            sortRequests(filteredRequests, criteria)
        }
        .stateIn(
            scope = viewModelScope,
            started = kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val connectivityManager = application.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            super.onAvailable(network)
            Log.d("DLRequestViewModel", "Internet konekcija dostupna. Pokrecem refresh...")
            refreshRequests(true)
        }

        override fun onLost(network: Network) {
            super.onLost(network)
            Log.d("DLRequestViewModel", "Internet konekcija izgubljena.")
        }
    }

    init {
        val networkRequest = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
        refreshRequests(true)
    }

    fun refreshRequests(silent: Boolean = false) {
        viewModelScope.launch {
            _isRefreshing.value = true
            repository.refreshDLRequests { success ->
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

    fun toggleFavoriteRequest(request: DLRequest) {
        viewModelScope.launch {
            repository.toggleFavoriteDLRequest(request)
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


    private fun filterRequests(requests: List<DLRequest>, searchText: String): List<DLRequest> {
        if (searchText.isBlank()) {
            return requests
        }
        val lowerCaseSearchText = searchText.lowercase()
        return requests.filter { request ->
            (request.entity?.lowercase()?.contains(lowerCaseSearchText) ?: false) ||
                    (request.canton?.lowercase()?.contains(lowerCaseSearchText) ?: false) ||
                    (request.municipality?.lowercase()?.contains(lowerCaseSearchText) ?: false) ||
                    (request.institution?.lowercase()?.contains(lowerCaseSearchText) ?: false) ||
                    request.year.toString().contains(lowerCaseSearchText) ||
                    request.month.toString().contains(lowerCaseSearchText)
        }
    }

    private fun sortRequests(requests: List<DLRequest>, criteria: SortCriteria): List<DLRequest> {
        return when (criteria) {
            SortCriteria.NONE -> requests
            SortCriteria.INSTITUTION_ASC -> requests.sortedBy { it.institution }
            SortCriteria.INSTITUTION_DESC -> requests.sortedByDescending { it.institution }
            SortCriteria.TOTAL_ASC -> requests.sortedBy { it.total }
            SortCriteria.TOTAL_DESC -> requests.sortedByDescending { it.total }
            SortCriteria.YEAR_ASC -> requests.sortedBy { it.year }
            SortCriteria.YEAR_DESC -> requests.sortedByDescending { it.year }
        }
    }

    fun userMessageShown() {
        _userMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        connectivityManager.unregisterNetworkCallback(networkCallback)
        Log.d("DLRequestViewModel", "Network callback un-registrovan.")
    }
}