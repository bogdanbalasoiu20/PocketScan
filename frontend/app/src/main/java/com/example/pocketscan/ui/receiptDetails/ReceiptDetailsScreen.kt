package com.example.pocketscan.ui.receiptDetails

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.storage.entity.ReceiptItemEntity
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun ReceiptDetailsScreen(
    receiptId: Long,
    dao: ReceiptDao,
    onBack: () -> Unit
) {
    val vm = remember { ReceiptDetailsViewModel(dao, receiptId) }

    val receipt by vm.receipt.collectAsState(initial = null)
    val receiptItems by vm.items.collectAsState(
        initial = emptyList<ReceiptItemEntity>()
    )

    Column(Modifier.padding(16.dp)) {

        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }

        receipt?.let {
            OutlinedTextField(
                value = it.merchant,
                onValueChange = vm::updateMerchant,
                label = { Text("Merchant") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            Text(
                SimpleDateFormat("dd MMM yyyy").format(Date(it.createdAt)),
                style = MaterialTheme.typography.titleMedium
            )

            Text("Total: ${"%.2f".format(it.totalAmount)} RON")

            Spacer(Modifier.height(16.dp))
        }

        LazyColumn {
            items(
                items = receiptItems,
                key = { it.id }
            ) { item ->
                Text("${item.name} - ${item.price} RON")
            }
        }
    }
}
