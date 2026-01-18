package com.example.pocketscan.ui.welcome

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pocketscan.ui.home.BudgetProgressCard
import com.example.pocketscan.ui.home.DashboardPreviewCard
import com.example.pocketscan.ui.home.HomeViewModel

enum class BottomNavItem {
    HOME, SCAN, HISTORY, SETTINGS
}

@Composable
fun WelcomeScreen(
    onScanClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onSettingsClick: () -> Unit,
    homeViewModel: HomeViewModel
) {
    var selectedItem by remember { mutableStateOf(BottomNavItem.HOME) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedItem == BottomNavItem.HOME,
                    onClick = { selectedItem = BottomNavItem.HOME },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )

                NavigationBarItem(
                    selected = selectedItem == BottomNavItem.SCAN,
                    onClick = {
                        selectedItem = BottomNavItem.SCAN
                        onScanClick()
                    },
                    icon = { Icon(Icons.Default.CameraAlt, contentDescription = "Scan") },
                    label = { Text("Scan") }
                )

                NavigationBarItem(
                    selected = selectedItem == BottomNavItem.HISTORY,
                    onClick = {
                        selectedItem = BottomNavItem.HISTORY
                        onHistoryClick()
                    },
                    icon = { Icon(Icons.Default.Receipt, contentDescription = "History") },
                    label = { Text("History") }
                )

                NavigationBarItem(
                    selected = selectedItem == BottomNavItem.SETTINGS,
                    onClick = {
                        selectedItem = BottomNavItem.SETTINGS
                        onSettingsClick()
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }
        }
    ) { innerPadding ->

        HomeContent(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            onDashboardClick = onDashboardClick,
            onBudgetClick = onSettingsClick,
            viewModel = homeViewModel
        )

    }
}



@Composable
fun HomeContent(
    modifier: Modifier = Modifier,
    onDashboardClick: () -> Unit,
    onBudgetClick: () -> Unit,
    viewModel: HomeViewModel
) {
    val usage by viewModel.budgetUsage.collectAsState()
    val preview by viewModel.dashboardPreview.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
    }


    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "PocketScan",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "Welcome back 👋",
            style = MaterialTheme.typography.bodyLarge
        )



        BudgetProgressCard(
            usage = usage,
            onClick = onBudgetClick
        )

        DashboardPreviewCard(
            state = preview,
            onClick = onDashboardClick
        )
    }
}

