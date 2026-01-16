package com.example.pocketscan.ui.dashboard

import android.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.pocketscan.viewmodel.DashboardViewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.time.Month
import java.time.format.TextStyle
import java.util.*

@Composable
fun LineChartDashboardPage(
    viewModel: DashboardViewModel
) {
    val monthlyTotals by viewModel.monthlyTotals.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMonthlyTotals(months = 6)
    }

    if (monthlyTotals.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No data for selected period",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Spending over time",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(16.dp))

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            factory = { context ->
                LineChart(context).apply {

                    description.isEnabled = false
                    legend.isEnabled = false

                    setTouchEnabled(true)
                    setPinchZoom(false)
                    setScaleEnabled(false)

                    axisRight.isEnabled = false

                    xAxis.apply {
                        position = XAxis.XAxisPosition.BOTTOM
                        granularity = 1f
                        setDrawGridLines(false)
                        textColor = Color.WHITE
                    }

                    axisLeft.apply {
                        setDrawGridLines(true)
                        gridColor = Color.DKGRAY
                        textColor = Color.WHITE
                    }
                }
            },
            update = { chart ->

                val entries = monthlyTotals.mapIndexed { index, item ->
                    Entry(index.toFloat(), item.total.toFloat())
                }

                val dataSet = LineDataSet(entries, "").apply {
                    color = Color.CYAN
                    lineWidth = 2f
                    setDrawCircles(true)
                    setDrawValues(false)
                    circleRadius = 4f
                    setCircleColor(Color.CYAN)
                    mode = LineDataSet.Mode.CUBIC_BEZIER
                }

                chart.data = LineData(dataSet)

                chart.xAxis.valueFormatter =
                    IndexAxisValueFormatter(
                        monthlyTotals.map {
                            Month.of(it.month)
                                .getDisplayName(TextStyle.SHORT, Locale.getDefault())
                        }
                    )

                chart.invalidate()
            }
        )
    }
}
