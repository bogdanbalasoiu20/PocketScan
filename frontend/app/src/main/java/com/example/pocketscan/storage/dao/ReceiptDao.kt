package com.example.pocketscan.storage.dao

import androidx.room.*
import com.example.pocketscan.storage.entity.ReceiptEntity
import com.example.pocketscan.storage.entity.ReceiptItemEntity
import com.example.pocketscan.storage.model.CategoryTotal

@Dao
interface ReceiptDao {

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


    @Query("SELECT * FROM receipts ORDER BY createdAt DESC")
    suspend fun getAllReceipts(): List<ReceiptEntity>

    @Query("""
        SELECT category, SUM(price) as total
        FROM receipt_items
        GROUP BY category
    """)
    suspend fun sumByCategory(): List<CategoryTotal>


    @Query("""
        SELECT COUNT(*) FROM receipt_items
        WHERE receiptId = :receiptId
    """)
    suspend fun countItems(receiptId: Long): Long

    @Query("SELECT * FROM receipts WHERE id = :id")
    suspend fun getReceiptById(id: Long): ReceiptEntity

    @Query("UPDATE receipts SET merchant = :merchant WHERE id = :id")
    suspend fun updateMerchant(id: Long, merchant: String)

    @Query("""
    SELECT * FROM receipt_items
    WHERE receiptId = :receiptId
""")
    suspend fun getItemsForReceipt(receiptId: Long): List<ReceiptItemEntity>

}
