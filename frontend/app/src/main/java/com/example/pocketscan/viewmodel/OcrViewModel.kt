package com.example.pocketscan.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.pocketscan.network.ApiClient
import com.example.pocketscan.network.OcrService
import com.example.pocketscan.network.dto.CategoryCorrection
import com.example.pocketscan.network.dto.CategoryCorrectionsRequest
import com.example.pocketscan.network.dto.OcrItem
import com.example.pocketscan.network.dto.OcrResponse
import com.example.pocketscan.storage.repository.ReceiptRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.ResponseBody
import java.io.File

class OcrViewModel(
    val receiptRepository: ReceiptRepository
) : ViewModel() {

    private val service = ApiClient.retrofit.create(OcrService::class.java)

    private val _ocrResult = MutableStateFlow<OcrResponse?>(null)
    val ocrResult = _ocrResult.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _currentImageId = MutableStateFlow<String?>(null)
    val currentImageId = _currentImageId.asStateFlow()

    fun setCurrentImageId(id: String) {
        _currentImageId.value = id
    }

    private fun ResponseBody?.safeString(): String =
        try { this?.string().orEmpty() } catch (_: Exception) { "" }

    suspend fun uploadReceipt(photoFile: File): Boolean {
        _loading.value = true
        _ocrResult.value = null

        Log.d(
            "OCR_DEBUG",
            "Uploading file: path=${photoFile.absolutePath}, " +
                    "exists=${photoFile.exists()}, " +
                    "size=${photoFile.length()} bytes"
        )

        return try {
            val requestBody =
                photoFile.asRequestBody("image/jpeg".toMediaType())

            val part = MultipartBody.Part.createFormData(
                "file",
                photoFile.name,
                requestBody
            )

            Log.d(
                "OCR_DEBUG",
                "Multipart created: name=${photoFile.name}, contentType=image/jpeg"
            )

            val response = service.uploadReceipt(part)

            Log.d(
                "OCR_DEBUG",
                "Response: code=${response.code()}, success=${response.isSuccessful}"
            )

            if (response.isSuccessful) {
                _ocrResult.value = response.body()
                Log.d("OCR_DEBUG", "OCR success, items=${response.body()?.items?.size}")
                true
            } else {
                Log.e(
                    "OCR_DEBUG",
                    "OCR failed: ${response.code()} ${response.message()} " +
                            "error=${response.errorBody()?.string()}"
                )
                false
            }
        } catch (e: Exception) {
            Log.e("OCR_DEBUG", "Exception during OCR upload: ${e.message}", e)
            false
        } finally {
            _loading.value = false
        }
    }


    suspend fun submitCorrections(corrections: List<CategoryCorrection>): Boolean {
        return try {
            val body = CategoryCorrectionsRequest(items = corrections)
            val resp = service.submitCorrections(body)

            if (!resp.isSuccessful) {
                Log.e(
                    "OCR_FEEDBACK",
                    "HTTP ${resp.code()} ${resp.message()} err=${resp.errorBody().safeString()}"
                )
            }

            resp.isSuccessful
        } catch (e: Exception) {
            Log.e("OCR_FEEDBACK", "Exception: ${e.message}", e)
            false
        }
    }

    suspend fun saveCurrentReceipt(
        imageId: String,
        items: List<OcrItem>
    ): Boolean {
        val result = _ocrResult.value ?: return false

        val updatedResult = result.copy(items = items)

        receiptRepository.saveOcrResult(
            ocr = updatedResult,
            imageId = imageId
        )

        return true
    }
}
