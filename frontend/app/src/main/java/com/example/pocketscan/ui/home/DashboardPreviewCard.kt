package com.example.pocketscan.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun DashboardPreviewCard(
    state: DashboardPreviewState?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Monthly insights",
                    style = MaterialTheme.typography.titleMedium
                )
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = null
                )
            }

            if (state == null) {
                Text(
                    text = "Not enough data yet",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            // Most visited
            Text(
                text = "🏪 Most visited: ${state.mostVisitedMerchant ?: "-"} " +
                        "(${state.mostVisitedCount} receipts)",
                style = MaterialTheme.typography.bodyMedium
            )

            // Top spending
            Text(
                text = "💸 Top spending: ${state.topSpendingMerchant ?: "-"} " +
                        "(${state.topSpendingAmount.toInt()} RON)",
                style = MaterialTheme.typography.bodyMedium
            )

            // Trend
            val isUp = state.spendingChangePercent >= 0
            val trendColor =
                if (isUp) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector =
                        if (isUp) Icons.Default.ArrowUpward
                        else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    tint = trendColor
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text =
                        "Spending ${if (isUp) "up" else "down"} " +
                                "${kotlin.math.abs(state.spendingChangePercent)}% vs last month",
                    color = trendColor,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
