package com.example.zavrsnimobilne.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.zavrsnimobilne.navigation.Routes

@Composable
fun HomeScreen(
    navController: NavHostController,
    paddingValues: PaddingValues

) {
    val options = listOf("Izdate dozvole", "Zahtevi")
    var selectedOption by remember { mutableStateOf(options[0]) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Izaberi šta želiš da pregledaš:")

        options.forEach { option ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                RadioButton(
                    selected = selectedOption == option,
                    onClick = { selectedOption = option }
                )
                Text(text = option)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            when (selectedOption) {
                "Izdate dozvole" -> navController.navigate(Routes.ISSUED_DL)
                "Zahtevi" -> navController.navigate(Routes.REQUESTS_DL)
            }
        }) {
            Text("Prikaži")
        }
    }
}
