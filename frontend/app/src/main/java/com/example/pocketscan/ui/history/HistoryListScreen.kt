package com.example.pocketscan.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pocketscan.ui.welcome.CustomBottomNavItem
import java.text.SimpleDateFormat
import java.util.Date

enum class BottomNavItem {
    HOME, SCAN, HISTORY, SETTINGS
}

@Composable
fun HistoryListScreen(
    viewModel: HistoryViewModel,
    onOpenReceipt: (Long) -> Unit,
    onScanClick: () -> Unit,
    onHomeClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    var selectedItem by remember { mutableStateOf(BottomNavItem.HISTORY) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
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
                        onClick = {
                            selectedItem = BottomNavItem.HOME
                            onHomeClick()
                        }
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
                        onClick = {  }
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
        HistoryListContent(
            viewModel = viewModel,
            onOpenReceipt = onOpenReceipt,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HistoryListContent(
    viewModel: HistoryViewModel,
    onOpenReceipt: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val refreshing by viewModel.isRefreshing.collectAsState()
    val dateFilter by viewModel.dateFilter.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val merchants by viewModel.merchants.collectAsState()
    val selectedMerchant by viewModel.selectedMerchant.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = refreshing,
        onRefresh = { viewModel.load() }
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Transaction History",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedMerchant ?: "All Merchants",
                        onValueChange = {},
                        readOnly = true,
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp), // Rotunjit
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Merchants") },
                            onClick = {
                                viewModel.onMerchantSelected(null)
                                expanded = false
                            }
                        )
                        merchants.forEach { merchant ->
                            DropdownMenuItem(
                                text = { Text(merchant) },
                                onClick = {
                                    viewModel.onMerchantSelected(merchant)
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModernFilterChip(
                        selected = dateFilter == DateFilter.ALL,
                        label = "All",
                        onClick = { viewModel.onDateFilterChange(DateFilter.ALL) }
                    )

                    ModernFilterChip(
                        selected = dateFilter == DateFilter.LAST_7_DAYS,
                        label = "7 Days",
                        onClick = { viewModel.onDateFilterChange(DateFilter.LAST_7_DAYS) }
                    )

                    ModernFilterChip(
                        selected = dateFilter == DateFilter.LAST_30_DAYS,
                        label = "30 Days",
                        onClick = { viewModel.onDateFilterChange(DateFilter.LAST_30_DAYS) }
                    )

                    val isCustomDate = dateFilter == DateFilter.EXACT_DATE
                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isCustomDate) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = if (!isCustomDate) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                        modifier = Modifier.height(32.dp).align(Alignment.CenterVertically)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if(isCustomDate) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isCustomDate && selectedDate != null) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = SimpleDateFormat("dd MMM").format(Date(selectedDate!!)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.surfaceVariant)

            when (state) {
                HistoryState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }

                HistoryState.Empty -> EmptyStateMessage(
                    icon = Icons.Default.ReceiptLong,
                    message = "No receipts yet",
                    subMessage = "Scan your first receipt to see it here."
                )

                is HistoryState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text(
                        text = (state as HistoryState.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                is HistoryState.Success -> {
                    val items = (state as HistoryState.Success).items

                    if (items.isEmpty()) {
                        EmptyStateMessage(
                            icon = Icons.Default.FilterList,
                            message = "No results found",
                            subMessage = "Try adjusting your filters."
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp, start = 20.dp, end = 20.dp), // Spatiu jos pentru navbar + padding lateral
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(items, key = { it.id }) { item ->
                                HistoryItemRow(item) { onOpenReceipt(item.id) }
                            }
                        }
                    }
                }
            }
        }

        PullRefreshIndicator(
            refreshing = refreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            viewModel.onExactDateSelected(it)
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}


@Composable
fun ModernFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(size = 8.dp)
    )
}

@Composable
fun EmptyStateMessage(icon: androidx.compose.ui.graphics.vector.ImageVector, message: String, subMessage: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = 60.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}