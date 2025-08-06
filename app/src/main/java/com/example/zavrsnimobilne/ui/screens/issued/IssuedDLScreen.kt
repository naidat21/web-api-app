package com.example.zavrsnimobilne.ui.screens.issued

import androidx.compose.foundation.layout.*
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
import com.example.zavrsnimobilne.viewmodel.DLIssuedViewModel
import com.example.zavrsnimobilne.viewmodel.SortCriteria

@Composable
fun IssuedDLScreen(
    navController: NavController,
    paddingValues: PaddingValues
) {
    val viewModel: DLIssuedViewModel = viewModel()
    val cards by viewModel.dlCards.collectAsState()
    val searchText by viewModel.searchText.collectAsState()
    val sortCriteria by viewModel.sortCriteria.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()
    var showSortMenu by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    userMessage?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message)
            viewModel.userMessageShown()
        }
    }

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
            // 🔍 Pretraga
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
                Text("Sortiraj: ${getSortCriteriaLabel(criteria = sortCriteria)}")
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
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                if (cards.isEmpty()) {
                    Text(
                        text = "Nema sačuvanih kartica. Povežite se na internet da osvežite listu.",
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    DLCardList(
                        dlCards = cards,
                        navController = navController,
                        onFavoriteClick = { viewModel.toggleFavoriteCard(it) },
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
        SortCriteria.TOTAL_ASC -> "Ukupno izdato (najmanje prvo)"
        SortCriteria.TOTAL_DESC -> "Ukupno izdato (najviše prvo)"
        SortCriteria.YEAR_ASC -> "Godina (najstarije prvo)"
        SortCriteria.YEAR_DESC -> "Godina (najnovije prvo)"
    }
}
