package com.example.pocketscan.domain.usecase

import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.ui.home.DashboardPreviewState
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.min

class GetDashboardPreviewUseCase(
    private val receiptDao: ReceiptDao
) {

    suspend fun execute(): DashboardPreviewState? {

        val now = YearMonth.now()
        val lastMonth = now.minusMonths(1)

        val today = LocalDate.now()
        val dayOfMonth = today.dayOfMonth

        // -------------------------
        // CURRENT MONTH: 1 -> today
        // -------------------------
        val currentStart = now.atDay(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant().toEpochMilli()

        val currentEnd = now.atDay(dayOfMonth)
            .atTime(23, 59, 59)
            .atZone(ZoneId.systemDefault())
            .toInstant().toEpochMilli()

        // -------------------------
        // LAST MONTH: 1 -> same day
        // -------------------------
        val lastDay = min(dayOfMonth, lastMonth.lengthOfMonth())

        val lastStart = lastMonth.atDay(1)
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant().toEpochMilli()

        val lastEnd = lastMonth.atDay(lastDay)
            .atTime(23, 59, 59)
            .atZone(ZoneId.systemDefault())
            .toInstant().toEpochMilli()

        // -------------------------
        // Totals
        // -------------------------
        val currentTotal = receiptDao.sumForPeriod(currentStart, currentEnd)
        val lastTotal = receiptDao.sumForPeriod(lastStart, lastEnd)

        // -------------------------
        // Merchant stats (current month)
        // -------------------------
        val currentStats =
            receiptDao.getMerchantStatsForMonth(now.toString())

        if (currentStats.isEmpty()) return null

        val mostVisitedStat =
            currentStats.maxByOrNull { it.receiptCount }

        val topSpendingStat =
            currentStats.maxByOrNull { it.total }

        // -------------------------
        // Percentage change
        // -------------------------
        val changePercent =
            if (lastTotal == 0.0) {
                if (currentTotal == 0.0) 0
                else 100
            } else {
                (((currentTotal - lastTotal) / lastTotal) * 100).toInt()
            }

        return DashboardPreviewState(
            mostVisitedMerchant = mostVisitedStat?.merchant,
            mostVisitedCount = mostVisitedStat?.receiptCount ?: 0,
            topSpendingMerchant = topSpendingStat?.merchant,
            topSpendingAmount = topSpendingStat?.total ?: 0.0,
            spendingChangePercent = changePercent
        )
    }
}
