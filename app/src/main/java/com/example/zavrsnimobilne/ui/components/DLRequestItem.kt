package com.example.zavrsnimobilne.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.zavrsnimobilne.data.model.request.DLRequest

@Composable
fun DLRequestItem(
    request: DLRequest,
    onRequestClick: (DLRequest) -> Unit,
    onFavoriteClick: (DLRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(8.dp)
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onRequestClick(request) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text("Institucija: ${request.institution ?: "N/A"}", style = MaterialTheme.typography.titleMedium)
                Text("Entitet: ${request.entity ?: "N/A"}")
                Text("Kanton: ${request.canton ?: "N/A"}")
                Text("Opština: ${request.municipality ?: "N/A"}")
                Text("Godina/Mjesec: ${request.year}/${request.month}")
                Text("Muški ukupno: ${request.maleTotal}")
                Text("Ženski ukupno: ${request.femaleTotal}")
                Text("Ukupno: ${request.total}", style = MaterialTheme.typography.bodyLarge)
            }
            IconButton(onClick = { onFavoriteClick(request) }) {
                Icon(
                    imageVector = if (request.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (request.isFavorite) "Ukloni iz favorita" else "Dodaj u favorite",
                    tint = if (request.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}