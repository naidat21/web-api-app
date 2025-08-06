package com.example.zavrsnimobilne.ui.screens.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.zavrsnimobilne.data.model.issued.DLCard
import com.example.zavrsnimobilne.data.model.request.DLRequest
import com.example.zavrsnimobilne.navigation.Routes
import com.example.zavrsnimobilne.ui.components.DLCardItem
import com.example.zavrsnimobilne.ui.components.DLRequestItem
import com.example.zavrsnimobilne.viewmodel.FavoritesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    navController: NavController,
    favoritesViewModel: FavoritesViewModel = viewModel()
) {
    val favoriteIssuedCards by favoritesViewModel.favoriteIssuedCards.collectAsState()
    val favoriteDLRequests by favoritesViewModel.favoriteDLRequests.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Moji Favoriti") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("Izdate Dozvole") }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Zahtevi") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (selectedTabIndex) {
                0 -> {
                    if (favoriteIssuedCards.isEmpty()) {
                        Text(
                            text = "Nema omiljenih izdatih dozvola.",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            items(favoriteIssuedCards) { card ->
                                DLCardItem(
                                    card = card,
                                    onCardClick = { clickedCard ->
                                        val entity = clickedCard.entity?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
                                        val canton = clickedCard.canton?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
                                        val municipality = clickedCard.municipality?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null" // <-- ISPRAVLJENO OVDE
                                        val institution = clickedCard.institution?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
                                        val updateDate = clickedCard.dateUpdate?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"

                                        navController.navigate(
                                            Routes.ISSUED_DL_DETAILS
                                                .replace("{entity}", entity)
                                                .replace("{canton}", canton)
                                                .replace("{municipality}", municipality)
                                                .replace("{institution}", institution)
                                                .replace("{year}", clickedCard.year.toString())
                                                .replace("{month}", clickedCard.month.toString())
                                                .replace("{updateDate}", updateDate)
                                                .replace("{issuedMale}", clickedCard.issuedFirstTimeMaleTotal.toString())
                                                .replace("{replacedMale}", clickedCard.replacedMaleTotal.toString())
                                                .replace("{issuedFemale}", clickedCard.issuedFirstTimeFemaleTotal.toString())
                                                .replace("{replacedFemale}", clickedCard.replacedFemaleTotal.toString())
                                                .replace("{total}", clickedCard.total.toString())
                                        )
                                    },
                                    onFavoriteClick = { cardToToggle ->
                                        favoritesViewModel.toggleFavoriteIssuedCard(cardToToggle)
                                    }
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (favoriteDLRequests.isEmpty()) {
                        Text(
                            text = "Nema omiljenih zahteva.",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            items(favoriteDLRequests) { request ->
                                DLRequestItem(
                                    request = request,
                                    onRequestClick = { clickedRequest ->
                                        val entity = clickedRequest.entity?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
                                        val canton = clickedRequest.canton?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
                                        val municipality = clickedRequest.municipality?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
                                        val institution = clickedRequest.institution?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
                                        val updateDate = clickedRequest.dateUpdate?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"

                                        navController.navigate(
                                            Routes.REQUESTS_DL_DETAILS
                                                .replace("{entity}", entity)
                                                .replace("{canton}", canton)
                                                .replace("{municipality}", municipality)
                                                .replace("{institution}", institution)
                                                .replace("{year}", clickedRequest.year.toString())
                                                .replace("{month}", clickedRequest.month.toString())
                                                .replace("{updateDate}", updateDate)
                                                .replace("{maleTotal}", clickedRequest.maleTotal.toString())
                                                .replace("{femaleTotal}", clickedRequest.femaleTotal.toString())
                                                .replace("{total}", clickedRequest.total.toString())
                                        )
                                    },
                                    onFavoriteClick = { requestToToggle ->
                                        favoritesViewModel.toggleFavoriteDLRequest(requestToToggle)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}