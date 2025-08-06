package com.example.zavrsnimobilne.ui.screens.issued

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zavrsnimobilne.data.model.issued.DLCard
import com.example.zavrsnimobilne.viewmodel.DLIssuedViewModel
import androidx.compose.material.icons.filled.Share // <-- DODAJ OVAJ IMPORT

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssuedDLDetailsScreen(
    navController: NavController,
    entity: String,
    canton: String,
    municipality: String,
    institution: String,
    year: Int,
    month: Int,
    dateUpdate: String,
    issuedFirstTimeMaleTotal: Int,
    replacedMaleTotal: Int,
    issuedFirstTimeFemaleTotal: Int,
    replacedFemaleTotal: Int,
    total: Int,
    viewModel: DLIssuedViewModel = viewModel()
) {
    val allDlCards by viewModel.dlCards.collectAsState()

    val currentCard: DLCard? by remember(allDlCards) {
        derivedStateOf {
            allDlCards.find { card ->
                card.entity == entity.replace("{slash}", "/").replace("?", "{question}") &&
                        card.canton == canton.replace("{slash}", "/").replace("?", "{question}") &&
                        card.municipality == municipality.replace("{slash}", "/").replace("?", "{question}") &&
                        card.institution == institution.replace("{slash}", "/").replace("?", "{question}") &&
                        card.year == year &&
                        card.month == month
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalji Izdate Dozvole") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                },
                actions = {
                    currentCard?.let { card ->
                        IconButton(onClick = {
                            viewModel.toggleFavoriteCard(card)
                        }) {
                            Icon(
                                imageVector = if (card.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (card.isFavorite) "Ukloni iz favorita" else "Dodaj u favorite",
                                tint = if (card.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(onClick = {
                            val shareText = """
                                IDDEEA Podaci o izdatim vozačkim dozvolama:
                                Institucija: ${card.institution}
                                Entitet: ${card.entity}
                                Kanton: ${card.canton}
                                Opština: ${card.municipality}
                                Godina: ${card.year}
                                Mesec: ${card.month}
                                Ukupno izdatih: ${card.total}
                                Datum Ažuriranja: ${card.dateUpdate}
                                Više informacija: [Unesi ovde relevantan link ako postoji, npr. do ODP resursa]
                            """.trimIndent()

                            viewModel.shareContent(shareText)
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = "Podeli")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text("Institucija: ${institution.replace("{slash}", "/").replace("{question}", "?")}", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Entitet: ${entity.replace("{slash}", "/").replace("{question}", "?")}")
            Text("Kanton: ${canton.replace("{slash}", "/").replace("{question}", "?")}")
            Text("Opština: ${municipality.replace("{slash}", "/").replace("{question}", "?")}")
            Text("Godina: $year")
            Text("Mesec: $month")
            Text("Datum Ažuriranja: ${dateUpdate.replace("{slash}", "/").replace("{question}", "?")}")
            Text("Izdato (Muški): $issuedFirstTimeMaleTotal")
            Text("Zamijenjeno (Muški): $replacedMaleTotal")
            Text("Izdato (Ženski): $issuedFirstTimeFemaleTotal")
            Text("Zamijenjeno (Ženski): $replacedFemaleTotal")
            Text("Ukupno: $total", style = MaterialTheme.typography.titleLarge)
        }
    }
}