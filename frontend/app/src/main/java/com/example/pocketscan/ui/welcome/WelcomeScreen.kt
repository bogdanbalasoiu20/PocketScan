package com.example.pocketscan.ui.welcome

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.pocketscan.ui.home.BudgetProgressCard
import com.example.pocketscan.ui.home.DashboardPreviewCard
import com.example.pocketscan.ui.home.HomeHeader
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
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp,
                modifier = Modifier.height(64.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CustomBottomNavItem(
                        icon = Icons.Default.Home,
                        isSelected = selectedItem == BottomNavItem.HOME,
                        onClick = { selectedItem = BottomNavItem.HOME }
                    )

                    CustomBottomNavItem(
                        icon = Icons.Default.CameraAlt,
                        isSelected = selectedItem == BottomNavItem.SCAN,
                        onClick = {
                            selectedItem = BottomNavItem.SCAN
                            onScanClick()
                        }
                    )

                    CustomBottomNavItem(
                        icon = Icons.Default.Receipt,
                        isSelected = selectedItem == BottomNavItem.HISTORY,
                        onClick = {
                            selectedItem = BottomNavItem.HISTORY
                            onHistoryClick()
                        }
                    )

                    CustomBottomNavItem(
                        icon = Icons.Default.Settings,
                        isSelected = selectedItem == BottomNavItem.SETTINGS,
                        onClick = {
                            selectedItem = BottomNavItem.SETTINGS
                            onSettingsClick()
                        }
                    )
                }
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
fun CustomBottomNavItem(
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val iconColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

    val size = if (isSelected) 28.dp else 24.dp

    Box(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(size)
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
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadHomeData()
    }

    Column(
        modifier = modifier
            .verticalScroll(scrollState)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        HomeHeader()

        BudgetProgressCard(
            usage = usage,
            onClick = onBudgetClick
        )

        DashboardPreviewCard(
            state = preview,
            onClick = onDashboardClick
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

