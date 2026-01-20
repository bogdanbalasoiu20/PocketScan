package com.example.pocketscan

import BudgetAlertStore
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.pocketscan.camera.MainViewModel
import com.example.pocketscan.data.budget.BudgetRepositoryImpl
import com.example.pocketscan.domain.budget.BudgetAlertManager
import com.example.pocketscan.domain.usecase.BudgetUsageService
import com.example.pocketscan.domain.usecase.GetCategoryTotalsUseCase
import com.example.pocketscan.domain.usecase.GetDashboardPreviewUseCase
import com.example.pocketscan.domain.usecase.GetMerchantTotalsUseCase
import com.example.pocketscan.domain.usecase.GetMonthlyTotalsUseCase
import com.example.pocketscan.navigation.Routes
import com.example.pocketscan.storage.TempImageStoreImpl
import com.example.pocketscan.storage.db.DatabaseProvider
import com.example.pocketscan.storage.repository.ReceiptRepository
import com.example.pocketscan.ui.camera.CameraScreen
import com.example.pocketscan.ui.camera.ScanPermissionScreen
import com.example.pocketscan.ui.history.HistoryListScreen
import com.example.pocketscan.ui.history.HistoryViewModel
import com.example.pocketscan.ui.receiptDetails.ReceiptDetailsScreen
import com.example.pocketscan.ui.theme.PocketScanTheme
import com.example.pocketscan.ui.welcome.WelcomeScreen
import com.example.pocketscan.viewmodel.OcrViewModel
import com.example.pocketscan.results.ResultContainer
import com.example.pocketscan.ui.dashboard.DashboardScreen
import com.example.pocketscan.ui.home.HomeViewModel
import com.example.pocketscan.ui.settings.SettingsRoute
import com.example.pocketscan.viewmodel.DashboardViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var store: TempImageStoreImpl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        store = TempImageStoreImpl(this)

        val db = DatabaseProvider.get(this)
        val receiptDao = db.receiptDao()
        val receiptRepo = ReceiptRepository(receiptDao)
        val budgetRepository = BudgetRepositoryImpl(db.budgetDao())
        val dashboardPreviewUseCase = GetDashboardPreviewUseCase(receiptDao)


        val budgetUsageService = BudgetUsageService(
            receiptDao = receiptDao,
            budgetRepository = budgetRepository
        )

        val budgetAlertStore = BudgetAlertStore(this)

        val budgetAlertManager = BudgetAlertManager(
            context = this,
            budgetUsageService = budgetUsageService,
            alertStore = budgetAlertStore
        )


        lifecycleScope.launch {
            budgetAlertManager.checkAndNotify()
        }


//        lifecycleScope.launch {
//            receiptDao.deleteReceiptsByMerchant("PROFT BOM FOOD SRL")
//        }


        setContent {
            PocketScanTheme {

                // Camera permission
                var permissionPassed by remember { mutableStateOf(hasRequiredPermissions()) }
                if (!permissionPassed) {
                    ScanPermissionScreen(onGranted = { permissionPassed = true })
                    return@PocketScanTheme
                }

                // --- ViewModels ---
                val ocrVM: OcrViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return OcrViewModel(receiptRepo) as T
                        }
                    }
                )

                val cameraVM: MainViewModel = viewModel()

                val homeVM: HomeViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            return HomeViewModel(
                                budgetUsageService = budgetUsageService,
                                getDashboardPreview = dashboardPreviewUseCase
                            ) as T
                        }
                    }
                )



                val historyVM = remember {
                    HistoryViewModel(receiptDao)
                }

                val navController = rememberNavController()

                Scaffold { padding ->

                    NavHost(
                        navController = navController,
                        startDestination = "welcome",
                        modifier = Modifier.padding(padding)
                    ) {

                        composable("welcome") {
                            WelcomeScreen(
                                onScanClick = { navController.navigate("camera") },
                                onHistoryClick = { navController.navigate("history") },
                                onDashboardClick = { navController.navigate("dashboard") },
                                onSettingsClick = { navController.navigate("settings") },
                                homeViewModel = homeVM
                            )
                        }

                        composable("camera") {
                            CameraScreen(
                                navController = navController,
                                viewModel = cameraVM,
                                ocrVM = ocrVM,
                                imageStore = store
                            )
                        }

                        composable("results") {
                            val result by ocrVM.ocrResult.collectAsState()
                            val loading by ocrVM.loading.collectAsState()
                            val imageId by ocrVM.currentImageId.collectAsState()

                            ResultContainer(
                                loading = loading,
                                result = result,
                                imageId = imageId ?: return@composable,
                                onBack = { navController.popBackStack() },
                                viewModel = ocrVM,
                                onGoHome = {
                                    val success = navController.popBackStack(Routes.WELCOME, inclusive = false)

                                    if (!success) {
                                        navController.navigate(Routes.WELCOME) {
                                            popUpTo(0)
                                        }
                                    }
                                }
                            )
                        }

                        composable(
                            route = "history?merchant={merchant}",
                            arguments = listOf(
                                navArgument("merchant") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { backStackEntry ->

                            val merchant =
                                backStackEntry.arguments?.getString("merchant")

                            LaunchedEffect(merchant) {
                                historyVM.onMerchantSelected(merchant)
                            }


                            HistoryListScreen(
                                viewModel = historyVM,
                                onOpenReceipt = { id ->
                                    navController.navigate("receiptDetails/$id")
                                },
                                onHomeClick = {
                                    navController.popBackStack("welcome", inclusive = false)
                                },

                                onScanClick = {
                                    navController.navigate("camera")
                                },

                                        onSettingsClick = {
                                    navController.navigate("settings")
                                }
                            )
                        }


                        composable(
                            route = "receiptDetails/{id}",
                            arguments = listOf(
                                navArgument("id") { type = NavType.LongType }
                            )
                        ) { backStackEntry ->
                            val receiptId =
                                backStackEntry.arguments!!.getLong("id")

                            ReceiptDetailsScreen(
                                receiptId = receiptId,
                                dao = receiptDao,
                                imageStore = store,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("dashboard") {

                            val receiptItemDao = db.receiptItemDao()

                            val dashboardVM = remember {
                                DashboardViewModel(
                                    getCategoryTotals = GetCategoryTotalsUseCase(receiptItemDao = receiptItemDao),
                                    getMerchantTotals = GetMerchantTotalsUseCase(receiptItemDao = receiptItemDao),
                                    getMonthlyTotals = GetMonthlyTotalsUseCase(receiptDao)
                                )
                            }

                            DashboardScreen(
                                viewModel = dashboardVM,
                                navController = navController
                            )
                        }


                        composable("settings") {
                            SettingsRoute(navController = navController)
                        }


                    }
                }
            }
        }
    }

    private fun hasRequiredPermissions(): Boolean {
        return ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
}
