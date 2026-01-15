package com.example.pocketscan.ui.dashboard

import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.data.Entry


@Composable
fun CategoryPieSection(
    data: List<PieUiItem>,
    onCategorySelected: ((String) -> Unit)?
) {
    if (data.isEmpty()) return

    Column(modifier = Modifier.fillMaxWidth()) {

        CategoryPieChart(
            data = data,
            onCategorySelected = onCategorySelected
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(data) { item ->
                CategoryLegendRow(
                    item = item,
                    onClick =
                        onCategorySelected?.let {
                            { it(item.label) }
                        }
                )
            }
        }

    }
}


@Composable
internal fun CategoryPieChart(
    data: List<PieUiItem>,
    onCategorySelected: ((String) -> Unit)?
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
                legend.isEnabled = false
                isRotationEnabled = false
            }
        },
        update = { chart ->

            val entries = data.map {
                PieEntry(it.total.toFloat(), it.label)
            }

            val dataSet = PieDataSet(entries, "").apply {
                colors = data.map { it.color }
                sliceSpace = 2f
            }

            chart.data = PieData(dataSet).apply {
                setDrawValues(false)
            }

            chart.invalidate()

            if (onCategorySelected != null) {
                chart.setOnChartValueSelectedListener(object :
                    OnChartValueSelectedListener {

                    override fun onValueSelected(e: Entry?, h: Highlight?) {
                        val label = (e as? PieEntry)?.label ?: return
                        onCategorySelected(label)
                    }

                    override fun onNothingSelected() {}
                })
            } else {
                chart.setOnChartValueSelectedListener(null) // 🔑 dezactivat
            }
        }
    )
}



@Composable
internal fun CategoryLegendRow(
    item: PieUiItem,
    onClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null)
                    Modifier.clickable { onClick() }
                else
                    Modifier
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Row(
            modifier = Modifier
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(
                        color = ComposeColor(item.color),
                        shape = CircleShape
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = item.label,
                style = MaterialTheme.typography.bodyMedium,
                color = ComposeColor.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = "%.2f RON".format(item.total),
            style = MaterialTheme.typography.bodyMedium,
            color = ComposeColor.White
        )
    }
}

