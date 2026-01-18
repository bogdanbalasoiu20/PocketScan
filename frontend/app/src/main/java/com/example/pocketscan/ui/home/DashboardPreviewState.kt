package com.example.pocketscan.ui.home

data class DashboardPreviewState(
    val mostVisitedMerchant: String?,
    val mostVisitedCount: Int,
    val topSpendingMerchant: String?,
    val topSpendingAmount: Double,
    val spendingChangePercent: Int
)
