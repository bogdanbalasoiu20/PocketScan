package com.example.pocketscan.network.dto

data class CategoryCorrection(
    val product_name: String,
    val chosen_category: String
)

data class CategoryCorrectionsRequest(
    val items: List<CategoryCorrection>
)
