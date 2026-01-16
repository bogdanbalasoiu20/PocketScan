package com.example.pocketscan.ui.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pocketscan.domain.model.CategoryTotal
import com.github.mikephil.charting.utils.ColorTemplate

@Composable
fun PieDashboardPage(
    groupBy: PieGroupBy,
    totals: List<CategoryTotal>,
    onGroupByChange: (PieGroupBy) -> Unit,
    onMerchantClick: ((String) -> Unit)?
) {
    val pieItems = remember(totals) {
        val sorted = totals.sortedByDescending { it.total }

        val colors = mutableListOf<Int>().apply {
            addAll(ColorTemplate.MATERIAL_COLORS.toList())
            addAll(ColorTemplate.COLORFUL_COLORS.toList())
            addAll(ColorTemplate.JOYFUL_COLORS.toList())
            addAll(ColorTemplate.PASTEL_COLORS.toList())
        }

        sorted.mapIndexed { index, item ->
            PieUiItem(
                label = item.category,
                total = item.total,
                color = colors[index % colors.size]
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        PieGroupDropdown(
            selected = groupBy,
            onSelected = onGroupByChange
        )

        Spacer(Modifier.height(16.dp))

        CategoryPieSection(
            data = pieItems,
            onCategorySelected = onMerchantClick
        )
    }
}
