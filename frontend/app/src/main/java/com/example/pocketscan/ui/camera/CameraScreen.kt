package com.example.pocketscan.ui.camera

import android.graphics.Bitmap
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pocketscan.camera.CameraPreview
import com.example.pocketscan.camera.MainViewModel
import com.example.pocketscan.camera.PhotoBottomSheetContent
import com.example.pocketscan.camera.takePhoto
import com.example.pocketscan.storage.TempImageStoreImpl
import com.example.pocketscan.viewmodel.OcrViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    store: TempImageStoreImpl,
    navController: NavController,
    viewModel: MainViewModel,
    ocrVM: OcrViewModel
) {
    val ctx = LocalContext.current

    val controller = remember {
        LifecycleCameraController(ctx).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    val scope = rememberCoroutineScope()
    val scaffoldState = rememberBottomSheetScaffoldState()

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

            CameraPreview(
                controller = controller,
                modifier = Modifier.fillMaxSize()
            )

            IconButton(
                onClick = {
                    controller.cameraSelector =
                        if (controller.cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        else CameraSelector.DEFAULT_BACK_CAMERA
                },
                modifier = Modifier.offset(16.dp, 16.dp)
            ) {
                Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch camera")
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                IconButton(onClick = {
                    scope.launch { scaffoldState.bottomSheetState.expand() }
                }) {
                    Icon(Icons.Default.Photo, contentDescription = "Gallery")
                }

                IconButton(
                    onClick = {
                        takePhoto(
                            controller = controller,
                            context = ctx,
                            onCaptured = { viewModel.setPending(it) }
                        )
                    }
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = "Take photo")
                }
            }

            pending?.let { bitmap ->
                PendingPreview(
                    bitmap = bitmap,
                    onRetake = { viewModel.clearPending() },
                    onUse = {
                        scope.launch(Dispatchers.IO) {
                            val jpegBytes = bitmap.toJpegBytes()
                            val saved = store.writeJpeg(jpegBytes)

                            val result = ocrVM.processAndSaveReceipt(
                                bitmap = bitmap,
                                imageId = saved.id
                            )

                            withContext(Dispatchers.Main) {
                                viewModel.clearPending()
                                if (result != null) {
                                    navController.navigate("results")
                                } else {
                                    Toast.makeText(ctx, "OCR failed", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }

                    }
                )
            }
        }
    }
}


@Composable
fun PendingPreview(
    bitmap: Bitmap,
    onRetake: () -> Unit,
    onUse: () -> Unit
) {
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
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onRetake) { Text("Retake") }
                Button(onClick = onUse) { Text("Use photo") }
            }
        }
    }
}


fun Bitmap.toJpegBytes(): ByteArray {
    val stream = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.JPEG, 90, stream)
    return stream.toByteArray()
}
