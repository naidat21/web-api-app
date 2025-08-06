package com.example.zavrsnimobilne.ui.screens.issued

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.zavrsnimobilne.data.model.issued.DLCard
import com.example.zavrsnimobilne.navigation.Routes
import com.example.zavrsnimobilne.ui.components.DLCardItem // <-- VAŽNO: Importuj DLCardItem

@Composable
fun DLCardList(
    dlCards: List<DLCard>,
    navController: NavController,
    onFavoriteClick: (DLCard) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(dlCards) { card ->
            DLCardItem(
                card = card,
                onCardClick = { clickedCard ->
                    val entity = clickedCard.entity?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
                    val canton = clickedCard.canton?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
                    val municipality = clickedCard.municipality?.replace("/", "{slash}")?.replace("?", "{question}") ?: "null"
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
                onFavoriteClick = onFavoriteClick
            )
        }
    }
}