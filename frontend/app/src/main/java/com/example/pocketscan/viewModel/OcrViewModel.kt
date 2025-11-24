package com.example.pocketscan.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import com.example.pocketscan.network.ApiClient
import com.example.pocketscan.network.OcrService
import com.example.pocketscan.network.bitmapToMultipart
import com.example.pocketscan.network.dto.OcrResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class OcrViewModel : ViewModel() {

    private val service = ApiClient.retrofit.create(OcrService::class.java)

    private val _ocrResult = MutableStateFlow<OcrResponse?>(null)
    val ocrResult = _ocrResult.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    suspend fun upload(bitmap: Bitmap): Boolean {
        _loading.value = true
        _ocrResult.value = null

        return try {
            val part = bitmapToMultipart("receipt.jpg", bitmap)
            val response = service.uploadReceipt(part)

            if (response.isSuccessful) {
                _ocrResult.value = response.body()
                true
            } else {
                false
            }

        } catch (e: Exception) {
            false
        } finally {
            _loading.value = false
        }
    }
}

