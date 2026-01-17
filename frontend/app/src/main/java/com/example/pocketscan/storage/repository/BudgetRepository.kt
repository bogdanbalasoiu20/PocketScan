package com.example.pocketscan.storage.repository

import com.example.pocketscan.storage.entity.BudgetEntity

interface BudgetRepository {
    suspend fun getCurrentMonthBudget(): BudgetEntity?
    suspend fun saveBudget(amount: Double, currency: String = "RON")
    suspend fun deleteCurrentMonthBudget()
}