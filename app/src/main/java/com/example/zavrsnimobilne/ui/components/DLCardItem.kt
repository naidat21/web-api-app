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
import com.example.zavrsnimobilne.data.model.issued.DLCard

@Composable
fun DLCardItem(
    card: DLCard,
    onCardClick: (DLCard) -> Unit,
    onFavoriteClick: (DLCard) -> Unit,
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
                .clickable { onCardClick(card) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text("Institucija: ${card.institution ?: "N/A"}", style = MaterialTheme.typography.titleMedium)
                Text("Entitet: ${card.entity ?: "N/A"}")
                Text("Kanton: ${card.canton ?: "N/A"}")
                Text("Opština: ${card.municipality ?: "N/A"}")
                Text("Godina/Mjesec: ${card.year}/${card.month}")
                Text("Ukupno izdato: ${card.total}")
            }
            IconButton(onClick = { onFavoriteClick(card) }) {
                Icon(
                    imageVector = if (card.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (card.isFavorite) "Ukloni iz favorita" else "Dodaj u favorite",
                    tint = if (card.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}