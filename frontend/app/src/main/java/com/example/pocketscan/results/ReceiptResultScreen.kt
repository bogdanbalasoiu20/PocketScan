package com.example.pocketscan.ui.results

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pocketscan.network.dto.OcrResponse

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptResultScreen(
    data: OcrResponse,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan result") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Text("< Back") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text("Date: ${data.date ?: "Unknown"}")

            Spacer(Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(data.items.size) { i ->
                    val item = data.items[i]
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text("Qty: ${item.qty}")
                            Text("Unit price: ${item.unit_price}")
                            Text("Total: ${item.total_price}")
                        }
                    }
                }
            }
        }
    }
}
