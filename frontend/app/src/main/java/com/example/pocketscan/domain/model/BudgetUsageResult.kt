package com.example.pocketscan.domain.model

data class BudgetUsageResult(
    val spent: Double,
    val budget: Double,
    val percentage: Int,
    val remaining: Double,
    val alertsEnabled: Boolean
)
