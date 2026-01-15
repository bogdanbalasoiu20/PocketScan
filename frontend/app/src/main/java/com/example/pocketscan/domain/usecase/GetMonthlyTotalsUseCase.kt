package com.example.pocketscan.domain.usecase

import com.example.pocketscan.domain.model.MonthlyTotal
import com.example.pocketscan.domain.utils.DateRangeUtils
import com.example.pocketscan.storage.dao.ReceiptItemDao

class GetMonthlyTotalsUseCase(
    private val receiptItemDao: ReceiptItemDao
) {
    suspend operator fun invoke(
        months: Int
    ): List<MonthlyTotal> {
        val start = DateRangeUtils.lastMonthsStart(months)
        return receiptItemDao.sumByMonth(start)
    }
}
