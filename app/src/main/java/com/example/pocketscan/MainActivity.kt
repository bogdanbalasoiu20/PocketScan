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
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pocketscan.camera.CameraPreview
import com.example.pocketscan.camera.MainViewModel
import com.example.pocketscan.camera.PhotoBottomSheetContent
import com.example.pocketscan.image.ImageNormalize
import com.example.pocketscan.storage.TempImageStoreImpl
import com.example.pocketscan.ui.camera.ScanPermissionScreen
import com.example.pocketscan.ui.theme.PocketScanTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    // Temp store (cache) for persisted images
    private lateinit var store: TempImageStoreImpl

    /**
     * Entry point. Requests camera permission if needed, sets up CameraX UI, and cleanup for temp files.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        store = TempImageStoreImpl(this)
        store.cleanup(maxAgeHours = 24, maxFiles = 50)

        setContent {
            PocketScanTheme {
                var permissionPassed by remember { mutableStateOf(hasRequiredPermissions()) }

                if (!permissionPassed) {
                    ScanPermissionScreen(onGranted = { permissionPassed = true })
                    return@PocketScanTheme
                }

                val scope = rememberCoroutineScope()
                val scaffoldState = rememberBottomSheetScaffoldState()
                val controller = remember {
                    LifecycleCameraController(applicationContext).apply {
                        setEnabledUseCases(CameraController.IMAGE_CAPTURE)
                    }
                }
                val viewModel = viewModel<MainViewModel>()
                val images by viewModel.images.collectAsState()
                val pending by viewModel.pending.collectAsState()

                BottomSheetScaffold(
                    scaffoldState = scaffoldState,
                    sheetPeekHeight = 0.dp,
                    sheetContent = {
                        PhotoBottomSheetContent(
                            bitmaps = images,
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
                        CameraPreview(controller = controller, modifier = Modifier.fillMaxSize())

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
                            Icon(imageVector = Icons.Filled.Cameraswitch, contentDescription = "Switch camera")
                        }

                        // Bottom row: open sheet + capture
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            IconButton(onClick = { scope.launch { scaffoldState.bottomSheetState.expand() } }) {
                                Icon(imageVector = Icons.Default.Photo, contentDescription = "Open gallery")
                            }
                            IconButton(
                                onClick = {
                                    // Capture: set only 'pending' (no disk write here)
                                    takePhoto(
                                        controller = controller,
                                        onCaptured = { bmp -> viewModel.setPending(bmp) }
                                    )
                                }
                            ) {
                                Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Take photo")
                            }
                        }

                        // Overlay: Confirm / Retake for the pending photo
                        pending?.let { p ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Image(
                                        bitmap = p.asImageBitmap(),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Button(onClick = { viewModel.clearPending() }) {
                                            Text("Retake")
                                        }
                                        Button(onClick = {
                                            // Persist on Confirm: compress + write + handoff
                                            lifecycleScope.launch(Dispatchers.IO) {
                                                val jpeg = ImageNormalize.compressJpegAdaptive(
                                                    src = p,
                                                    targetBytes = 1_500_000,
                                                    minQ = 60
                                                )
                                                val id = store.writeJpeg(jpeg)

                                                // Notify + update UI
                                                withContext(Dispatchers.Main) {
                                                    viewModel.confirmedImageEvents.emit(id.id to id.uri.toString())
                                                    viewModel.addConfirmedPreview(p)
                                                    viewModel.clearPending()
                                                    Log.d("Confirm", "Saved id=${id.id}, size=${jpeg.size / 1024}KB")
                                                }
                                            }
                                        }) {
                                            Text("Use photo")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Capture a single frame and prepare a normalized preview (no persistence here).
     * Steps:
     * 1) ImageProxy -> Bitmap
     * 2) Rotate + mirror (front)
     * 3) Auto-crop near-black borders
     */
    private fun takePhoto(
        controller: LifecycleCameraController,
        onCaptured: (Bitmap) -> Unit
    ) {
        controller.takePicture(
            ContextCompat.getMainExecutor(applicationContext),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val raw = image.toBitmap()
                    val rotation = image.imageInfo.rotationDegrees
                    val isFront = controller.cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA

                    val oriented = ImageNormalize.applyOrientation(raw, rotation, isFront)
                    val cropped = ImageNormalize.autoCropBlackBorders(oriented, threshold = 12)

                    onCaptured(cropped)
                    image.close()
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e("Camera", "Couldn't take photo: ", exception)
                    Toast.makeText(this@MainActivity, "Capture failed: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    /** Checks CAMERA runtime permission. */
    private fun hasRequiredPermissions(): Boolean {
        return CAMERAX_PERMISSIONS.all {
            ContextCompat.checkSelfPermission(applicationContext, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    companion object {
        private val CAMERAX_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
    }
}
