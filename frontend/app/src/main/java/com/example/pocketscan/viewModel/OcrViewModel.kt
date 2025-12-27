package com.example.pocketscan.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketscan.network.ApiClient
import com.example.pocketscan.network.OcrService
import com.example.pocketscan.network.bitmapToMultipart
import com.example.pocketscan.network.dto.CategoryCorrection
import com.example.pocketscan.network.dto.CategoryCorrectionsRequest
import com.example.pocketscan.network.dto.OcrResponse
import com.example.pocketscan.storage.repository.ReceiptRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody

class OcrViewModel(
    private val receiptRepository: ReceiptRepository   // ⬅️ NOU
) : ViewModel() {

    private val service = ApiClient.retrofit.create(OcrService::class.java)

    private val _ocrResult = MutableStateFlow<OcrResponse?>(null)
    val ocrResult = _ocrResult.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private fun ResponseBody?.safeString(): String =
        try { this?.string().orEmpty() } catch (_: Exception) { "" }

    /**
     * EXISTENT – NU îl schimbăm
     * Face OCR și setează StateFlow-urile.
     */
    suspend fun upload(bitmap: Bitmap): Boolean {
        _loading.value = true
        _ocrResult.value = null

        return try {
            val part = bitmapToMultipart("receipt.jpg", bitmap)
            val response = service.uploadReceipt(part)

            if (response.isSuccessful) {
                val body = response.body()
                Log.d("OCR_UPLOAD", "HTTP ${response.code()} success bodyNull=${body == null}")
                _ocrResult.value = body
                body != null
            } else {
                Log.e(
                    "OCR_UPLOAD",
                    "HTTP ${response.code()} ${response.message()} err=${response.errorBody().safeString()}"
                )
                false
            }
        } catch (e: Exception) {
            Log.e("OCR_UPLOAD", "Exception: ${e.message}", e)
            false
        } finally {
            _loading.value = false
        }
    }

    /**
     * NOU – STRICT pentru local storage (Task 46–47)
     * NU afectează UI-ul existent.
     */
    suspend fun processAndSaveReceipt(
        bitmap: Bitmap,
        imageId: String
    ): OcrResponse? {
        val success = upload(bitmap)
        if (!success) return null

        val result = _ocrResult.value
        if (result != null) {
            receiptRepository.saveOcrResult(
                ocr = result,
                imageId = imageId
            )
        }
        return result
    }


    /**
     * EXISTENT – feedback AI
     */
    suspend fun submitCorrections(corrections: List<CategoryCorrection>): Boolean {
        return try {
            val body = CategoryCorrectionsRequest(items = corrections)
            val resp = service.submitCorrections(body)

            if (!resp.isSuccessful) {
                Log.e(
                    "OCR_FEEDBACK",
                    "HTTP ${resp.code()} ${resp.message()} err=${resp.errorBody().safeString()}"
                )
            } else {
                Log.d("OCR_FEEDBACK", "HTTP ${resp.code()} success")
            }

            resp.isSuccessful
        } catch (e: Exception) {
            Log.e("OCR_FEEDBACK", "Exception: ${e.message}", e)
            false
        }
    }
}
