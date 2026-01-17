package com.example.pocketscan.storage.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey
    val month: String,
    val amount: Double,
    val currency: String = "RON",
    val alertsEnabled: Boolean = true
)