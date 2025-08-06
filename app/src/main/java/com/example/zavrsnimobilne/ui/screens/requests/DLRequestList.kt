package com.example.zavrsnimobilne.ui.screens.requests

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.zavrsnimobilne.data.model.request.DLRequest
import com.example.zavrsnimobilne.navigation.Routes
import com.example.zavrsnimobilne.ui.components.DLRequestItem

@Composable
fun DLRequestList(
    requests: List<DLRequest>,
    navController: NavController,
    onFavoriteClick: (DLRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(requests) { request ->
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
                onFavoriteClick = onFavoriteClick
            )
        }
    }
}