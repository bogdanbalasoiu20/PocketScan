package com.example.pocketscan.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pocketscan.viewmodel.DashboardViewModel
import com.github.mikephil.charting.utils.ColorTemplate
import java.time.LocalDate

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    navController: NavController
) {
    val groupBy by viewModel.groupBy.collectAsState()
    val totals by viewModel.totals.collectAsState()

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

    LaunchedEffect(Unit) {
        val now = LocalDate.now()
        viewModel.load(now.year, now.monthValue)
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Text(
            text = "Expenses breakdown",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(12.dp))

        PieGroupDropdown(
            selected = groupBy,
            onSelected = { viewModel.setGroupBy(it) }
        )

        Spacer(Modifier.height(16.dp))

        CategoryPieSection(
            data = pieItems,
            onCategorySelected =
                if (groupBy == PieGroupBy.MERCHANT) {
                    { value ->
                        navController.navigate("history?merchant=$value")
                    }
                } else {
                    null
                }
        )

    }
}
