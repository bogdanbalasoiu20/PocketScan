package com.example.pocketscan.camera

import android.content.Context
import android.graphics.Bitmap
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.core.content.ContextCompat
import com.example.pocketscan.image.ImageNormalize

fun takePhoto(
    controller: LifecycleCameraController,
    context: Context,
    onCaptured: (Bitmap) -> Unit
) {
    controller.takePicture(
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageCapturedCallback() {

            override fun onCaptureSuccess(image: ImageProxy) {
                try {
                    val raw = image.toBitmap()
                    val rotated = ImageNormalize.applyOrientation(
                        raw,
                        image.imageInfo.rotationDegrees,
                        controller.cameraSelector == androidx.camera.core.CameraSelector.DEFAULT_FRONT_CAMERA
                    )
                    val cropped = ImageNormalize.autoCropBlackBorders(rotated)

                    onCaptured(cropped)
                } finally {
                    image.close()
                }
            }

            override fun onError(exception: ImageCaptureException) {
                exception.printStackTrace()
            }
        }
    )
}
