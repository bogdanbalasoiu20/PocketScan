package com.example.pocketscan.network.dto

data class OcrItem(
    val name: String,
    val qty: Int,
    val unit_price: Double,
    val total_price: Double,
    val category: String? = null,
    val category_confidence: Double = 1.0,
    val needs_review: Boolean = false
)
