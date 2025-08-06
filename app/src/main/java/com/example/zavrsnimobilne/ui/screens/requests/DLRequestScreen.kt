package com.example.zavrsnimobilne.ui.screens.requests

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.zavrsnimobilne.data.model.request.DLRequest
import com.example.zavrsnimobilne.viewmodel.DLRequestViewModel
import com.example.zavrsnimobilne.viewmodel.SortCriteria
import com.example.zavrsnimobilne.navigation.Routes


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DLRequestScreen(
    navController: NavController,
    paddingValues: PaddingValues
) {
    val viewModel: DLRequestViewModel = viewModel()
    val requests by viewModel.dlRequests.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val sortCriteria by viewModel.sortCriteria.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()
    var showSortMenu by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { viewModel.onSearchTextChange(it) },
                label = { Text("Pretraži (institucija, opština, godina...)") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Pretraga") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sortiraj: ${getSortCriteriaLabel(sortCriteria)}")
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.Filled.List, contentDescription = "Sortiraj")
                }

                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    SortCriteria.entries.forEach { criteria ->
                        DropdownMenuItem(
                            text = { Text(getSortCriteriaLabel(criteria)) },
                            onClick = {
                                viewModel.onSortCriteriaChange(criteria)
                                showSortMenu = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isRefreshing) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                if (requests.isEmpty()) {
                    Text(
                        text = "Nema sačuvanih zahteva. Povežite se na internet da osvežite listu.",
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    DLRequestList(
                        requests = requests,
                        navController = navController,
                        onFavoriteClick = { viewModel.toggleFavoriteRequest(it) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}


@Composable
private fun getSortCriteriaLabel(criteria: SortCriteria): String {
    return when (criteria) {
        SortCriteria.NONE -> "Bez sortiranja"
        SortCriteria.INSTITUTION_ASC -> "Institucija (A-Z)"
        SortCriteria.INSTITUTION_DESC -> "Institucija (Z-A)"
        SortCriteria.TOTAL_ASC -> "Ukupno (najmanje prvo)"
        SortCriteria.TOTAL_DESC -> "Ukupno (najviše prvo)"
        SortCriteria.YEAR_ASC -> "Godina (najstarije prvo)"
        SortCriteria.YEAR_DESC -> "Godina (najnovije prvo)"
    }
}