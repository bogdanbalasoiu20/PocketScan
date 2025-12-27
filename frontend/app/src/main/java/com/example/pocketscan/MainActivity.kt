package com.example.pocketscan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.camera.core.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.*
import com.example.pocketscan.camera.CameraPreview
import com.example.pocketscan.camera.MainViewModel
import com.example.pocketscan.camera.PhotoBottomSheetContent
import com.example.pocketscan.image.ImageNormalize
import com.example.pocketscan.results.ResultContainer
import com.example.pocketscan.storage.TempImageStoreImpl
import com.example.pocketscan.storage.db.DatabaseProvider
import com.example.pocketscan.storage.repository.ReceiptRepository
import com.example.pocketscan.ui.camera.CameraScreen
import com.example.pocketscan.ui.camera.ScanPermissionScreen
import com.example.pocketscan.ui.results.ReceiptResultScreen
import com.example.pocketscan.ui.theme.PocketScanTheme
import com.example.pocketscan.viewmodel.OcrViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    private lateinit var store: TempImageStoreImpl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = TempImageStoreImpl(this)

        val db = DatabaseProvider.get(this)
        val receiptRepo = ReceiptRepository(db.receiptDao())

        setContent {
            PocketScanTheme {

                // permission
                var permissionPassed by remember { mutableStateOf(hasRequiredPermissions()) }
                if (!permissionPassed) {
                    ScanPermissionScreen(onGranted = { permissionPassed = true })
                    return@PocketScanTheme
                }

                LaunchedEffect(Unit) {
                    receiptRepo.getHistory()
                }

                val ocrVM: OcrViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return OcrViewModel(receiptRepo) as T
                        }
                    }
                )

                val cameraVM: MainViewModel = viewModel()
                val nav = rememberNavController()

                NavHost(
                    navController = nav,
                    startDestination = "camera"
                ) {

                    composable("camera") {
                        CameraScreen(
                            store = store,
                            navController = nav,
                            viewModel = cameraVM,
                            ocrVM = ocrVM
                        )
                    }

                    composable("results") {
                        val result by ocrVM.ocrResult.collectAsState()
                        val loading by ocrVM.loading.collectAsState()

                        ResultContainer(
                            loading = loading,
                            result = result,
                            onBack = { nav.popBackStack() },
                            viewModel = ocrVM
                        )
                    }
                }
            }
        }
    }

    private fun hasRequiredPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(
            applicationContext, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
}


