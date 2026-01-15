package com.example.pocketscan.storage.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.pocketscan.domain.model.CategoryTotal
import com.example.pocketscan.domain.model.MonthlyTotal

@Dao
interface ReceiptItemDao {

    @Query("""
        SELECT 
            ri.category AS category,
            SUM(ri.price) AS total
        FROM receipt_items ri
        INNER JOIN receipts r ON r.id = ri.receiptId
        WHERE r.createdAt BETWEEN :start AND :end
        GROUP BY ri.category
    """)
    suspend fun sumByCategory(
        start: Long,
        end: Long
    ): List<CategoryTotal>


    @Query("""
        SELECT 
            CAST(strftime('%Y', r.createdAt / 1000, 'unixepoch') AS INT) AS year,
            CAST(strftime('%m', r.createdAt / 1000, 'unixepoch') AS INT) AS month,
            SUM(ri.price) AS total
        FROM receipt_items ri
        INNER JOIN receipts r ON r.id = ri.receiptId
        WHERE r.createdAt >= :start
        GROUP BY year, month
        ORDER BY year, month
    """)
    suspend fun sumByMonth(
        start: Long
    ): List<MonthlyTotal>


    @Query("""
    SELECT 
        r.merchant AS category,
        SUM(ri.price) AS total
    FROM receipt_items ri
    INNER JOIN receipts r ON r.id = ri.receiptId
    WHERE r.createdAt BETWEEN :start AND :end
    GROUP BY r.merchant
""")
    suspend fun sumByMerchant(
        start: Long,
        end: Long
    ): List<CategoryTotal>

}
