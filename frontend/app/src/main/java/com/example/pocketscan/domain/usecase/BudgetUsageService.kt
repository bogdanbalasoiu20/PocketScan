package com.example.pocketscan.domain.usecase

import com.example.pocketscan.domain.model.BudgetUsageResult
import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.domain.utils.MonthUtils
import com.example.pocketscan.storage.repository.BudgetRepository
import kotlin.math.floor

class BudgetUsageService(
    private val receiptDao: ReceiptDao,
    private val budgetRepository: BudgetRepository
) {

    suspend fun computeUtilization(): BudgetUsageResult? {
        val budget = budgetRepository.getCurrentMonthBudget() ?: return null

        val (start, end) = MonthUtils.currentMonthRange()
        val spent = receiptDao.sumForPeriod(start, end)

        val percentage = floor((spent / budget.amount) * 100).toInt()
        val remaining = (budget.amount - spent).coerceAtLeast(0.0)

        return BudgetUsageResult(
            spent = spent,
            budget = budget.amount,
            percentage = percentage,
            remaining = remaining,
            alertsEnabled = budget.alertsEnabled
        )
    }

}