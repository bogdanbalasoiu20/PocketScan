package com.example.pocketscan.storage.dao

import androidx.room.*
import com.example.pocketscan.storage.entity.ReceiptEntity
import com.example.pocketscan.storage.entity.ReceiptItemEntity
import com.example.pocketscan.storage.model.CategoryTotal

@Dao
interface ReceiptDao {

    // --- INSERTS ---

    @Insert
    suspend fun insertReceipt(receipt: ReceiptEntity): Long

    @Insert
    suspend fun insertItems(items: List<ReceiptItemEntity>)

    @Transaction
    suspend fun insertReceiptWithItems(
        receipt: ReceiptEntity,
        items: List<ReceiptItemEntity>
    ) {
        val receiptId = insertReceipt(receipt)
        insertItems(items.map { it.copy(receiptId = receiptId) })
    }

    // --- READ ---

    @Query("SELECT * FROM receipts ORDER BY createdAt DESC")
    suspend fun getAllReceipts(): List<ReceiptEntity>

    @Query("""
        SELECT category, SUM(price) as total
        FROM receipt_items
        GROUP BY category
    """)
    suspend fun sumByCategory(): List<CategoryTotal>
}
