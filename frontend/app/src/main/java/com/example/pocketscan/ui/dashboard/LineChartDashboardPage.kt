package com.example.pocketscan.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pocketscan.viewmodel.DashboardViewModel

@Composable
fun LineChartDashboardPage(
    viewModel: DashboardViewModel
) {
    val monthlyTotals by viewModel.monthlyTotals.collectAsState()
    val selectedRange by viewModel.monthRange.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMonthlyTotals()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        Text(
            text = "Spending Trends",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        TimeRangeSelector(
            selected = selectedRange,
            onSelected = { viewModel.setMonthRange(it) }
        )

        if (monthlyTotals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No data available for this period", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            // --- FIX: Calculăm totalul AICI, ca să fie vizibil peste tot ---
            val totalSum = monthlyTotals.sumOf { it.total }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Total Spending",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "${totalSum.toInt()} Lei",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.height(24.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    ) {
                        NativeLineChart(
                            data = monthlyTotals,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // --- Acum putem folosi totalSum și aici ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val maxMonth = monthlyTotals.maxByOrNull { it.total }
                if (maxMonth != null) {
                    StatInfoCard(
                        label = "Highest Month",
                        value = "${maxMonth.total.toInt()} Lei"
                    )
                }

                // Evităm împărțirea la zero
                val avg = if (monthlyTotals.isNotEmpty()) totalSum / monthlyTotals.size else 0.0

                StatInfoCard(
                    label = "Average / Month",
                    value = "${avg.toInt()} Lei"
                )
            }
        }
    }
}

@Composable
fun StatInfoCard(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}