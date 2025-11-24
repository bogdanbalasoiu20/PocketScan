package com.example.pocketscan.network

import android.graphics.Bitmap
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.ByteArrayOutputStream

fun bitmapToMultipart(name: String, bitmap: Bitmap): MultipartBody.Part {
    val stream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
    val bytes = stream.toByteArray()

    val reqBody = RequestBody.create(
        "image/jpeg".toMediaType(),
        bytes
    )

    return MultipartBody.Part.createFormData(
        "file", name, reqBody
    )
}
