package com.example.pocketscan.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import java.text.SimpleDateFormat
import java.util.Date

@OptIn(ExperimentalMaterialApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HistoryListScreen(
    viewModel: HistoryViewModel,
    onOpenReceipt: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val refreshing by viewModel.isRefreshing.collectAsState()
    val dateFilter by viewModel.dateFilter.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = refreshing,
        onRefresh = { viewModel.load() }
    )

    val merchants by viewModel.merchants.collectAsState()
    val selectedMerchant by viewModel.selectedMerchant.collectAsState()


    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {

        Column {

            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                placeholder = { Text("Caută după merchant…") }
            )

            var expanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                OutlinedTextField(
                    value = selectedMerchant ?: "Toate magazinele",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Filtrează după magazin") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Toate magazinele") },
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = dateFilter == DateFilter.ALL,
                    onClick = { viewModel.onDateFilterChange(DateFilter.ALL) },
                    label = { Text("Toate") }
                )

                FilterChip(
                    selected = dateFilter == DateFilter.LAST_7_DAYS,
                    onClick = { viewModel.onDateFilterChange(DateFilter.LAST_7_DAYS) },
                    label = { Text("7 zile") }
                )

                FilterChip(
                    selected = dateFilter == DateFilter.LAST_30_DAYS,
                    onClick = { viewModel.onDateFilterChange(DateFilter.LAST_30_DAYS) },
                    label = { Text("30 zile") }
                )
            }


            TextButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Text(
                    if (dateFilter == DateFilter.EXACT_DATE && selectedDate != null) {
                        SimpleDateFormat("dd MMM yyyy").format(Date(selectedDate!!))
                    } else {
                        "Alege o zi"
                    }
                )

            }

            when (state) {
                HistoryState.Loading -> Box(
                    Modifier.fillMaxSize(),
                    Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                HistoryState.Empty -> Box(
                    Modifier.fillMaxSize(),
                    Alignment.Center
                ) {
                    Text("Scanează primul bon 📸")
                }

                is HistoryState.Error -> Box(
                    Modifier.fillMaxSize(),
                    Alignment.Center
                ) {
                    Text((state as HistoryState.Error).message)
                }

                is HistoryState.Success -> {
                    val items = (state as HistoryState.Success).items

                    if (items.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 48.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Text(
                                text = "Nu există bonuri pentru filtrele selectate",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn {
                            items(
                                items,
                                key = { it.id }
                            ) { item ->
                                HistoryItemRow(item) {
                                    onOpenReceipt(item.id)
                                }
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


    @OptIn(ExperimentalMaterial3Api::class)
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
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Anulează")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
