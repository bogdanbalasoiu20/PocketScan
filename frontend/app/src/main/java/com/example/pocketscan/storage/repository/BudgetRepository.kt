package com.example.pocketscan.storage.repository

import com.example.pocketscan.storage.entity.BudgetEntity

interface BudgetRepository {
    suspend fun getCurrentMonthBudget(): BudgetEntity?
    suspend fun saveBudget(amount: Double,alertsEnabled: Boolean,currency: String = "RON")
    suspend fun deleteCurrentMonthBudget()
}