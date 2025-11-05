package com.example.pocketscan.core.camera

import android.net.Uri

interface CameraService {
    /**
     * Pornește captura și scrie în [targetUri] (primit de la ReceiptStorage).
     * Returnează Success(uriFinal) sau Failure(exception) fără să arunce mai departe.
     */
    suspend fun takePicture(targetUri: Uri) : Result<Uri>
}