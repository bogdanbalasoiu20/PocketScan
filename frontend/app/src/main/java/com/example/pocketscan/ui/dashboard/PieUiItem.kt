package com.example.pocketscan.ui.dashboard

import androidx.compose.ui.graphics.Color

data class PieUiItem(
    val label: String,
    val total: Double,
    val color: Color,
    val percentage: Float
)