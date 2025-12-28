package com.example.pocketscan.ui.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.unit.dp

@Composable
fun HistoryListScreen(
    viewModel: HistoryViewModel,
    onOpenReceipt: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()

    Column {
        OutlinedTextField(
            value = "",
            onValueChange = viewModel::onSearch,
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            placeholder = { Text("Caută după merchant…") }
        )

        when (state) {
            HistoryState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }

            HistoryState.Empty -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text("Scanează primul bon 📸")
            }

            is HistoryState.Error -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                Text((state as HistoryState.Error).message)
            }

            is HistoryState.Success -> {
                LazyColumn {
                    items(
                        (state as HistoryState.Success).items,
                        key = { it.id }
                    ) {
                        HistoryItemRow(it) { onOpenReceipt(it.id) }
                    }
                }
            }
        }
    }
}

