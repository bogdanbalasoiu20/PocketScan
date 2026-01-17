package com.example.pocketscan.storage.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.pocketscan.storage.entity.BudgetEntity

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets WHERE month = :month LIMIT 1")
    suspend fun getBudgetForMonth(month: String): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)

    @Delete
    suspend fun deleteBudget(budget: BudgetEntity)

    @Query("DELETE FROM budgets WHERE month = :month")
    suspend fun deleteByMonth(month: String)
}