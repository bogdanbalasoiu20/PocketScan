package com.example.pocketscan.domain.budget

import BudgetAlertStore
import android.content.Context
import android.widget.Toast
import com.example.pocketscan.domain.usecase.BudgetUsageService
import com.example.pocketscan.domain.utils.BudgetThreshold
import com.example.pocketscan.domain.utils.ThresholdDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.YearMonth

class BudgetAlertManager(
    private val context: Context,
    private val budgetUsageService: BudgetUsageService,
    private val alertStore: BudgetAlertStore
) {

    suspend fun checkAndNotify() {
        val result = budgetUsageService.computeUtilization() ?: return

        if (!result.alertsEnabled) return

        val currentMonth = YearMonth.now().toString()
        alertStore.resetIfNewMonth(currentMonth)

        val previous = alertStore.getLastPercentage()
        val current = result.percentage

        val events = ThresholdDetector.detect(previous, current)

        events.forEach {
            when (it) {
                BudgetThreshold.NINETY ->
                    showToast("You reached 90% of your monthly budget")

                BudgetThreshold.HUNDRED ->
                    showToast("You exceeded your monthly budget")
            }
        }

        alertStore.savePercentage(current)
    }

    private suspend fun showToast(message: String) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
}

