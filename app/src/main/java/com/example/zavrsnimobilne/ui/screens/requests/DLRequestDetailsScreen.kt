package com.example.zavrsnimobilne.ui.screens.requests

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
import com.example.zavrsnimobilne.data.model.request.DLRequest
import com.example.zavrsnimobilne.viewmodel.DLRequestViewModel
import androidx.compose.material.icons.filled.Share // <-- DODAJ OVAJ IMPORT

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DLRequestDetailsScreen(
    navController: NavController,
    entity: String,
    canton: String,
    municipality: String,
    institution: String,
    year: Int,
    month: Int,
    dateUpdate: String,
    maleTotal: Int,
    femaleTotal: Int,
    total: Int,
    viewModel: DLRequestViewModel = viewModel()
) {
    val allDlRequests by viewModel.dlRequests.collectAsState()

    val currentRequest: DLRequest? by remember(allDlRequests) {
        derivedStateOf {
            allDlRequests.find { request ->
                request.entity == entity.replace("{slash}", "/").replace("?", "{question}") &&
                        request.canton == canton.replace("{slash}", "/").replace("?", "{question}") &&
                        request.municipality == municipality.replace("{slash}", "/").replace("?", "{question}") &&
                        request.institution == institution.replace("{slash}", "/").replace("?", "{question}") &&
                        request.year == year &&
                        request.month == month
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalji Zahteva") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Nazad")
                    }
                },
                actions = {
                    currentRequest?.let { request ->
                        // Dugme za deljenje
                        IconButton(onClick = {
                            val shareText = """
                                Detalji Zahteva za vozačku dozvolu:
                                Institucija: ${request.institution}
                                Entitet: ${request.entity}
                                Kanton: ${request.canton}
                                Opština: ${request.municipality}
                                Godina: ${request.year}
                                Mesec: ${request.month}
                                Datum ažuriranja: ${request.dateUpdate}
                                Muški Ukupno: ${request.maleTotal}
                                Ženski Ukupno: ${request.femaleTotal}
                                Ukupno Zahteva: ${request.total}
                            """.trimIndent()
                            viewModel.shareContent(shareText)
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = "Deli")
                        }

                        IconButton(onClick = {
                            viewModel.toggleFavoriteRequest(request)
                        }) {
                            Icon(
                                imageVector = if (request.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (request.isFavorite) "Ukloni iz favorita" else "Dodaj u favorite",
                                tint = if (request.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
            Text("Muški Ukupno: $maleTotal")
            Text("Ženski Ukupno: $femaleTotal")
            Text("Ukupno: $total", style = MaterialTheme.typography.titleLarge)
        }
    }
}