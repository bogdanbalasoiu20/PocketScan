package com.example.pocketscan.ui.dashboard

import android.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.pocketscan.domain.model.CategoryTotal
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.utils.ColorTemplate

/* ---------------------------------------------------------
   WRAPPER: Pie mare + listă scrollabilă
--------------------------------------------------------- */

@Composable
fun CategoryPieSection(
    data: List<CategoryTotal>,
    onCategorySelected: (String) -> Unit
) {
    if (data.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        CategoryPieChart(
            data = data,
            onCategorySelected = onCategorySelected
        )

        Spacer(modifier = Modifier.height(8.dp))

        CategoryLegendList(
            data = data,
            onCategorySelected = onCategorySelected
        )
    }
}

/* ---------------------------------------------------------
   PIE CHART – doar desen (mare, centrat)
--------------------------------------------------------- */

@Composable
private fun CategoryPieChart(
    data: List<CategoryTotal>,
    onCategorySelected: (String) -> Unit
) {
    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp),
        factory = { context ->
            PieChart(context).apply {
                description.isEnabled = false

                isDrawHoleEnabled = true
                holeRadius = 65f
                transparentCircleRadius = 70f

                setDrawEntryLabels(false)

                // ❌ NU folosim legenda chart-ului
                legend.isEnabled = false
            }
        },
        update = { chart ->

            val sorted = data.sortedByDescending { it.total }

            val entries = sorted.map {
                PieEntry(it.total.toFloat(), it.category)
            }

            val colors = mutableListOf<Int>().apply {
                addAll(ColorTemplate.MATERIAL_COLORS.toList())
                addAll(ColorTemplate.COLORFUL_COLORS.toList())
                addAll(ColorTemplate.JOYFUL_COLORS.toList())
                addAll(ColorTemplate.PASTEL_COLORS.toList())
            }

            val dataSet = PieDataSet(entries, "").apply {
                this.colors = colors.take(entries.size)
                sliceSpace = 2f
            }

            chart.data = PieData(dataSet).apply {
                setDrawValues(false)
            }

            chart.invalidate()

            chart.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                override fun onValueSelected(e: Entry?, h: Highlight?) {
                    val category = (e as? PieEntry)?.label ?: return
                    onCategorySelected(category)
                }

                override fun onNothingSelected() {}
            })
        }
    )
}

/* ---------------------------------------------------------
   LISTĂ CATEGORII – scrollabilă
--------------------------------------------------------- */

@Composable
private fun CategoryLegendList(
    data: List<CategoryTotal>,
    onCategorySelected: (String) -> Unit
) {
    val sorted = data.sortedByDescending { it.total }

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 240.dp)
    ) {
        items(sorted) { item ->
            CategoryLegendRow(
                category = item.category,
                amount = item.total,
                onClick = { onCategorySelected(item.category) }
            )
        }
    }
}

/* ---------------------------------------------------------
   RÂND INDIVIDUAL
--------------------------------------------------------- */

@Composable
private fun CategoryLegendRow(
    category: String,
    amount: Double,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.bodyMedium,
            color = androidx.compose.ui.graphics.Color.White
        )

        Text(
            text = "%.2f RON".format(amount),
            style = MaterialTheme.typography.bodyMedium,
            color = androidx.compose.ui.graphics.Color.White
        )
    }
}
