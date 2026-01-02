package com.example.pocketscan.network.dto

data class OcrResponse(
    val items: List<OcrItem>,
    val date: String?,
    val raw_lines: List<String>,
    val merchant: String?
)

