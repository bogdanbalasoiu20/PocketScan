package com.example.pocketscan

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketscan.camera.CameraPreview
import com.example.pocketscan.camera.MainViewModel
import com.example.pocketscan.camera.PhotoBottomSheetContent
import com.example.pocketscan.camera.toBitmap
import com.example.pocketscan.image.ImageNormalize
import com.example.pocketscan.storage.TempImageStoreImpl
import com.example.pocketscan.ui.theme.PocketScanTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    // Temp store for compressed images in app cache
    private lateinit var store: TempImageStoreImpl

    /**
     * Entry point. Requests camera permission, sets up CameraX UI and temp-store cleanup.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!hasRequiredPermissions()) {
            ActivityCompat.requestPermissions(this, CAMERAX_PERMISSIONS, 0)
        }

        store = TempImageStoreImpl(this)
        store.cleanup(maxAgeHours = 24, maxFiles = 50)

        setContent {
            PocketScanTheme {
                val scope = rememberCoroutineScope()
                val scaffoldState = rememberBottomSheetScaffoldState()
                val controller = remember {
                    LifecycleCameraController(applicationContext).apply {
                        setEnabledUseCases(CameraController.IMAGE_CAPTURE)
                    }
                }
                val viewModel = viewModel<MainViewModel>()
                val bitmaps by viewModel.bitmaps.collectAsState()

                BottomSheetScaffold(
                    scaffoldState = scaffoldState,
                    sheetPeekHeight = 0.dp,
                    sheetContent = {
                        // Shows the list of confirmed photos
                        PhotoBottomSheetContent(
                            bitmaps = bitmaps,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                ) { padding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        // Live camera preview
                        CameraPreview(
                            controller = controller,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Toggle back/front camera
                        IconButton(
                            onClick = {
                                controller.cameraSelector =
                                    if (controller.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                                        CameraSelector.DEFAULT_FRONT_CAMERA
                                    else CameraSelector.DEFAULT_BACK_CAMERA
                            },
                            modifier = Modifier.offset(16.dp, 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Cameraswitch,
                                contentDescription = "Switch camera"
                            )
                        }

                        // Bottom row: open sheet + capture
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            // Open bottom sheet with saved/confirmed photos
                            IconButton(onClick = { scope.launch { scaffoldState.bottomSheetState.expand() } }) {
                                Icon(imageVector = Icons.Default.Photo, contentDescription = "Open gallery")
                            }

                            // Capture a photo (normalized preview to ViewModel; compressed save in background)
                            IconButton(
                                onClick = {
                                    takePhoto(
                                        controller = controller,
                                        onPhotoTaken = viewModel::onTakePhoto
                                    )
                                }
                            ) {
                                Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Take photo")
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Captures one frame, normalizes it for preview, and saves a compressed copy to cache.
     * Pipeline:
     * 1) ImageProxy -> Bitmap
     * 2) Rotate + mirror (front) via EXIF-like orientation
     * 3) Auto-crop near-black borders
     * 4) Send preview to UI
     * 5) Compress (~1.5MB) and persist to cache (mock store)
     */
    private fun takePhoto(
        controller: LifecycleCameraController,
        onPhotoTaken: (Bitmap) -> Unit
    ) {
        controller.takePicture(
            ContextCompat.getMainExecutor(applicationContext),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    super.onCaptureSuccess(image)

                    val raw = image.toBitmap()
                    val rotation = image.imageInfo.rotationDegrees
                    val isFront = controller.cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA

                    // Normalize preview: orientation + optional black-border crop
                    val oriented = ImageNormalize.applyOrientation(raw, rotation, isFront)
                    val cropped = ImageNormalize.autoCropBlackBorders(oriented, threshold = 12)

                    // Preview to UI
                    onPhotoTaken(cropped)

                    // Compressed save to cache (fulfills "Compress" in Task 19)
                    lifecycleScope.launch(Dispatchers.IO) {
                        val jpeg = ImageNormalize.compressJpegAdaptive(
                            src = cropped,
                            targetBytes = 1_500_000, // ~1.5MB
                            minQ = 60
                        )
                        val id = store.writeJpeg(jpeg)
                        withContext(Dispatchers.Main) {
                            Log.d("Normalize", "Saved temp id=${id.id}, size=${jpeg.size / 1024}KB")
                            // Toast.makeText(this@MainActivity, "Saved ~${jpeg.size/1024} KB", Toast.LENGTH_SHORT).show()
                        }
                    }

                    image.close()
                }

                override fun onError(exception: ImageCaptureException) {
                    super.onError(exception)
                    Log.e("Camera", "Couldn't take photo: ", exception)
                    Toast.makeText(
                        this@MainActivity,
                        "Capture failed: ${exception.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    /**
     * Checks runtime permissions (currently only CAMERA).
     */
    private fun hasRequiredPermissions(): Boolean {
        return CAMERAX_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(applicationContext, it) ==
                    PackageManager.PERMISSION_GRANTED
        }
    }

    companion object {
        /** Runtime permission set required for CameraX. */
        private val CAMERAX_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
    }
}
