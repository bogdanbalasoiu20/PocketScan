package com.example.pocketscan.storage.dao

import androidx.room.*
import com.example.pocketscan.domain.model.MonthlyTotal
import com.example.pocketscan.storage.entity.ReceiptEntity
import com.example.pocketscan.storage.entity.ReceiptItemEntity
import com.example.pocketscan.storage.model.CategoryTotal
import com.example.pocketscan.storage.model.MerchantStats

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


    @Query("""
    SELECT 
        CAST(strftime('%Y', createdAt / 1000, 'unixepoch') AS INT) AS year,
        CAST(strftime('%m', createdAt / 1000, 'unixepoch') AS INT) AS month,
        SUM(totalAmount) AS total
    FROM receipts
    WHERE createdAt >= :start
    GROUP BY year, month
    ORDER BY year, month
""")
    suspend fun sumReceiptsByMonth(
        start: Long
    ): List<MonthlyTotal>


    @Query("""
    SELECT COALESCE(SUM(totalAmount), 0)
    FROM receipts
    WHERE createdAt BETWEEN :start AND :end
""")
    suspend fun sumForPeriod(start: Long, end: Long): Double



    @Query("""
    SELECT 
        merchant AS merchant,
        COUNT(*) AS receiptCount,
        SUM(totalAmount) AS total
    FROM receipts
    WHERE strftime('%Y-%m', createdAt / 1000, 'unixepoch') = :yearMonth
    GROUP BY merchant
""")
    suspend fun getMerchantStatsForMonth(
        yearMonth: String
    ): List<MerchantStats>


    @Query("""
    DELETE FROM receipts
    WHERE merchant = :merchant
""")
    suspend fun deleteReceiptsByMerchant(merchant: String)




}
