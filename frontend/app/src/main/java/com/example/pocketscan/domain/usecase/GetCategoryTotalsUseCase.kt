package com.example.pocketscan.domain.usecase

import com.example.pocketscan.domain.model.CategoryTotal
import com.example.pocketscan.domain.utils.DateRangeUtils
import com.example.pocketscan.storage.dao.ReceiptItemDao

class GetCategoryTotalsUseCase(
    private val receiptItemDao: ReceiptItemDao
) {
    suspend operator fun invoke(
        year: Int,
        month: Int
    ): List<CategoryTotal> {
        val (start, end) = DateRangeUtils.monthRange(year, month)
        return receiptItemDao.sumByCategory(start, end)
    }
}
