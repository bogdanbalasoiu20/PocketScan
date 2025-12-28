package com.example.pocketscan.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HistoryListScreen(
    viewModel: HistoryViewModel,
    onOpenReceipt: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val query by viewModel.searchQuery.collectAsState()

    Column {

        OutlinedTextField(
            value = query,
            onValueChange = viewModel::onSearch,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            placeholder = { Text("Caută după merchant…") }
        )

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
                LazyColumn {
                    items(
                        (state as HistoryState.Success).items,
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
