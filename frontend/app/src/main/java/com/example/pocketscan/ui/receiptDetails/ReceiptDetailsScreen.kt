package com.example.pocketscan.ui.receiptDetails

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.pocketscan.storage.TempImageStore
import com.example.pocketscan.storage.dao.ReceiptDao
import com.example.pocketscan.storage.entity.ReceiptItemEntity
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun ReceiptDetailsScreen(
    receiptId: Long,
    dao: ReceiptDao,
    imageStore: TempImageStore,
    onBack: () -> Unit
) {
    val vm = remember {
        ReceiptDetailsViewModel(
            dao = dao,
            imageStore = imageStore,
            receiptId = receiptId
        )
    }

    val receipt by vm.receipt.collectAsState(initial = null)
    val receiptItems by vm.items.collectAsState(
        initial = emptyList<ReceiptItemEntity>()
    )
    val image by vm.image.collectAsState()

    // ⭐ STATE pentru fullscreen
    var showImageFullscreen by remember { mutableStateOf(false) }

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

        // 🖼️ Imagine mică (clickable)
        image?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Bon scanat",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(vertical = 8.dp)
                    .clickable { showImageFullscreen = true }
            )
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

    // 🖥️ FULLSCREEN IMAGE
    if (showImageFullscreen && image != null) {
        Dialog(onDismissRequest = { showImageFullscreen = false }) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                Image(
                    bitmap = image!!.asImageBitmap(),
                    contentDescription = "Bon scanat fullscreen",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )

                IconButton(
                    onClick = { showImageFullscreen = false },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
