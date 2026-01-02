package com.example.pocketscan.storage.repository

import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.storage.entity.ReceiptEntity
import com.example.pocketscan.storage.entity.ReceiptItemEntity
import com.example.pocketscan.network.dto.OcrResponse

class ReceiptRepository(
    private val dao: ReceiptDao
) {

    suspend fun saveOcrResult(
        ocr: OcrResponse,
        imageId: String?
    ) {
        val receipt = ReceiptEntity(
            createdAt = System.currentTimeMillis(),
            totalAmount = ocr.items.sumOf { it.total_price },
            merchant = ocr.merchant ?: "",
            imageId = imageId
        )

        val items = ocr.items.map {
            ReceiptItemEntity(
                receiptId = 0,
                name = it.name,
                category = it.category ?: "unknown",
                price = it.total_price
            )
        }

        dao.insertReceiptWithItems(receipt, items)
    }

    suspend fun getHistory() = dao.getAllReceipts()

    suspend fun totalsByCategory() = dao.sumByCategory()
}
