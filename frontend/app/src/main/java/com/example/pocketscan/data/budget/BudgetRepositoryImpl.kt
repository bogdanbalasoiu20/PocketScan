package com.example.pocketscan.data.budget

import com.example.pocketscan.storage.dao.BudgetDao
import com.example.pocketscan.storage.entity.BudgetEntity
import com.example.pocketscan.storage.repository.BudgetRepository
import java.time.YearMonth

class BudgetRepositoryImpl(
    private val budgetDao: BudgetDao
) : BudgetRepository {

    private fun currentMonth(): String =
        YearMonth.now().toString() // "2026-01"

    override suspend fun getCurrentMonthBudget(): BudgetEntity? {
        return budgetDao.getBudgetForMonth(currentMonth())
    }

    override suspend fun saveBudget(
        amount: Double,
        alertsEnabled: Boolean,
        currency: String
    ) {
        require(amount > 0) { "Budget amount must be positive" }

        val budget = BudgetEntity(
            month = currentMonth(),
            amount = amount,
            currency = currency,
            alertsEnabled = alertsEnabled
        )

        budgetDao.upsertBudget(budget)
    }


    override suspend fun deleteCurrentMonthBudget() {
        budgetDao.deleteByMonth(currentMonth())
    }
}
