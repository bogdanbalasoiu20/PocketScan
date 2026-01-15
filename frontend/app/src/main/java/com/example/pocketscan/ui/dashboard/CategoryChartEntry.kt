package com.example.pocketscan.ui.dashboard

import com.patrykandpatrick.vico.core.entry.ChartEntry

class CategoryChartEntry(
    override val x: Float,
    override val y: Float,
    val category: String
) : ChartEntry {

    override fun withY(y: Float): ChartEntry =
        CategoryChartEntry(
            x = x,
            y = y,
            category = category
        )
}
