package com.example.pocketscan.network

import com.example.pocketscan.network.dto.CategoryCorrectionsRequest
import com.example.pocketscan.network.dto.OcrResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface OcrService {

    @Multipart
    @POST("ocr/receipt")
    suspend fun uploadReceipt(
        @Part file: MultipartBody.Part
    ): Response<OcrResponse>

    @POST("categories/feedback")
    suspend fun submitCorrections(
        @Body body: CategoryCorrectionsRequest
    ): Response<Unit>

}
