package com.example.pocketscan.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pocketscan.domain.model.BudgetUsageResult

@Composable
fun BudgetProgressCard(
    usage: BudgetUsageResult?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Monthly budget",
                style = MaterialTheme.typography.titleMedium
            )

            if (usage == null) {
                Text(
                    text = "No budget set",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            val progress = (usage.percentage / 100f).coerceIn(0f, 1f)

            val barColor = when {
                usage.percentage < 70 -> Color(0xFF4CAF50)
                usage.percentage < 90 -> Color(0xFFFF9800)
                else -> Color(0xFFF44336)
            }

            LinearProgressIndicator(
                progress = progress,
                color = barColor,
                trackColor = barColor.copy(alpha = 0.2f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
            )

            Text(
                text = "${usage.spent.toInt()} / ${usage.budget.toInt()} RON (${usage.percentage}%)",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

