package com.example.pocketscan.domain.usecase

import com.example.pocketscan.domain.model.MonthlyTotal
import com.example.pocketscan.domain.utils.DateRangeUtils
import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.storage.dao.ReceiptItemDao

class GetMonthlyTotalsUseCase(
    private val receiptDao: ReceiptDao
) {
    suspend operator fun invoke(months: Int): List<MonthlyTotal> {
        val start = DateRangeUtils.lastMonthsStart(months)
        return receiptDao.sumReceiptsByMonth(start)
    }
}

