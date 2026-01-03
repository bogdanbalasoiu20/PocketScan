package com.example.pocketscan.ui.camera


import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pocketscan.camera.CameraPreview
import com.example.pocketscan.camera.MainViewModel
import com.example.pocketscan.camera.takePhoto
import com.example.pocketscan.storage.TempImageStore
import com.example.pocketscan.ui.utils.decodeCorrectlyOrientedBitmap
import com.example.pocketscan.ui.utils.overwriteWithRotatedBitmap
import com.example.pocketscan.viewmodel.OcrViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    navController: NavController,
    viewModel: MainViewModel,
    ocrVM: OcrViewModel,
    imageStore: TempImageStore
) {
    val ctx = LocalContext.current
    var isProcessing by remember { mutableStateOf(false) }


    val controller = remember {
        LifecycleCameraController(ctx).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    val scope = rememberCoroutineScope()
    val scaffoldState = rememberBottomSheetScaffoldState()

    val pendingFile by viewModel.pending.collectAsState()

    // PICK IMAGE FROM PHONE GALLERY
    val pickImageLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                val inputStream = ctx.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes != null) {
                    val file = File(
                        ctx.cacheDir,
                        "gallery_${System.currentTimeMillis()}.jpg"
                    )
                    file.writeBytes(bytes)
                    viewModel.setPending(file)
                }
            }
        }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 0.dp,
        sheetContent = {} //galeria internă dezactivată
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

            //Switch camera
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

            //ACTION BUTTONS
            if (!isProcessing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    IconButton(
                        onClick = { pickImageLauncher.launch("image/*") }
                    ) {
                        Icon(Icons.Default.Photo, contentDescription = "Upload photo")
                    }

                    IconButton(
                        onClick = {
                            takePhoto(
                                controller = controller,
                                context = ctx,
                                onCaptured = { file ->
                                    viewModel.setPending(file)
                                }
                            )
                        }
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Take photo")
                    }
                }
            }


            // PREVIEW + CONFIRM
            pendingFile?.let { file ->
                PendingPreview(
                    file = file,
                    isProcessing = isProcessing,
                    onRetake = { viewModel.clearPending() },
                    onUse = {
                        isProcessing = true
                        scope.launch(Dispatchers.IO) {

                            val bytes = file.readBytes()
                            val saved = imageStore.writeJpeg(bytes)
                            ocrVM.setCurrentImageId(saved.id)

                            overwriteWithRotatedBitmap(file)
                            val success = ocrVM.uploadReceipt(file)


                            withContext(Dispatchers.Main) {
                                isProcessing = false
                                viewModel.clearPending()
                                if (success) {
                                    navController.navigate("results")
                                } else {
                                    Toast.makeText(ctx, "OCR failed", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                )
            }

            AnimatedVisibility(
                visible = isProcessing,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            "Scanning receipt…",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }


        }
    }
}

@Composable
fun PendingPreview(
    file: File,
    isProcessing: Boolean,
    onRetake: () -> Unit,
    onUse: () -> Unit
) {
    val bitmap = remember(file) {
        decodeCorrectlyOrientedBitmap(file)
    }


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
                Button(
                    onClick = onRetake,
                    enabled = !isProcessing
                ) {
                    Text("Retake")
                }

                Button(
                    onClick = onUse,
                    enabled = !isProcessing
                ) {
                    Text("Use photo")
                }
            }

        }
    }
}