package com.example.pocketscan.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pocketscan.domain.model.CategoryTotal

@Composable
fun PieDashboardPage(
    groupBy: PieGroupBy,
    totals: List<CategoryTotal>,
    onGroupByChange: (PieGroupBy) -> Unit,
    onMerchantClick: ((String) -> Unit)?
) {
    val totalSpent = remember(totals) { totals.sumOf { it.total } }

    val pieItems = remember(totals) {
        val sorted = totals.sortedByDescending { it.total }

        val palette = listOf(
            Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFFFFC107),
            Color(0xFFE91E63), Color(0xFF9C27B0), Color(0xFF00BCD4), Color(0xFFFF5722)
        )

        sorted.mapIndexed { index, item ->
            PieUiItem(
                label = item.category,
                total = item.total,
                color = palette[index % palette.size],
                percentage = if (totalSpent > 0) (item.total / totalSpent).toFloat() else 0f
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        DashboardSegmentedControl(
            selected = groupBy,
            onSelected = onGroupByChange
        )

        if (totals.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nu există date pentru perioada selectată.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            CategoryPieSection(
                data = pieItems,
                onCategorySelected = onMerchantClick
            )
        }
    }
}