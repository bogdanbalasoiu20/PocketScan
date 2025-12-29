package com.example.pocketscan.ui.results

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import com.example.pocketscan.network.dto.OcrItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditOcrItemDialog(
    item: OcrItem,
    onDismiss: () -> Unit,
    onSave: (OcrItem) -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var qty by remember { mutableStateOf(item.qty.toString()) }
    var unitPrice by remember { mutableStateOf(item.unit_price.toString()) }
    var totalPrice by remember { mutableStateOf(item.total_price.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editează produs") },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedQty = qty.toIntOrNull() ?: item.qty
                    val parsedUnit = unitPrice.toDoubleOrNull() ?: item.unit_price
                    val parsedTotal = totalPrice.toDoubleOrNull() ?: item.total_price

                    onSave(
                        item.copy(
                            name = name,
                            qty = parsedQty,
                            unit_price = parsedUnit,
                            total_price = parsedTotal
                        )
                    )
                }
            ) {
                Text("Salvează")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anulează")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nume") })
                OutlinedTextField(qty, { qty = it }, label = { Text("Cantitate") })
                OutlinedTextField(unitPrice, { unitPrice = it }, label = { Text("Preț/unitate") })
                OutlinedTextField(totalPrice, { totalPrice = it }, label = { Text("Total") })
            }
        }
    )
}


