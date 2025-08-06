package com.example.zavrsnimobilne.ui.screens.chart

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zavrsnimobilne.viewmodel.DLIssuedViewModel
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart // <-- OVDE PROMENJENO: columnChart
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf

@Composable
fun IssuedChartScreen(
    paddingValues: PaddingValues,
    viewModel: DLIssuedViewModel = viewModel()
) {
    val chartData by viewModel.chartDataByEntity.collectAsState()

    val entityNames = remember(chartData) { chartData.keys.toList().sorted() }

    val entries = remember(chartData) {
        entityNames.mapIndexed { index, municipality ->
            entryOf(x = index.toFloat(), y = chartData[municipality]?.toFloat() ?: 0f)
        }
    }

    val chartModelProducer = remember { ChartEntryModelProducer() }

    LaunchedEffect(entries) {
        chartModelProducer.setEntries(listOf(entries))
    }

    val bottomAxisValueFormatter =
        remember(entityNames) {
            AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
                entityNames.getOrNull(value.toInt()) ?: ""
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        Text(
            text = "Broj izdatih karti po opštinama",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Chart(
            chart = columnChart(),
            chartModelProducer = chartModelProducer,
            startAxis = rememberStartAxis(),
            bottomAxis = rememberBottomAxis(valueFormatter = bottomAxisValueFormatter),
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
        )

        Spacer(modifier = Modifier.height(16.dp))

        val labels = remember(chartData) {
            chartData.keys.toList()
        }
        labels.forEachIndexed { index, label ->
            Text(text = "${index + 1}. $label")
        }
    }
}