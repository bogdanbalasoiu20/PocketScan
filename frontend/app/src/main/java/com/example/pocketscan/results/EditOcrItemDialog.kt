package com.example.pocketscan.ui.results

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.KeyboardType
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
    var qtyText by remember { mutableStateOf(item.qty.toString()) }
    var unitPriceText by remember { mutableStateOf(item.unit_price.toString()) }

    val qty = qtyText.toDoubleOrNull()
    val unitPrice = unitPriceText.toDoubleOrNull()

    // 🔍 VALIDĂRI
    val qtyError = qty == null || qty <= 0
    val unitPriceError = unitPrice == null || unitPrice <= 0
    val isValid = !qtyError && !unitPriceError

    val total = if (isValid) qty!! * unitPrice!! else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editează produs") },
        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = {
                    onSave(
                        item.copy(
                            name = name,
                            qty = qty!!.toInt(),
                            unit_price = unitPrice!!,
                            total_price = total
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

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nume produs") }
                )

                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text("Cantitate") },
                    isError = qtyError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    supportingText = {
                        if (qtyError) Text("Cantitatea trebuie să fie > 0")
                    }
                )

                // 🔢 NUMERIC + DECIMAL (unit price)
                OutlinedTextField(
                    value = unitPriceText,
                    onValueChange = { unitPriceText = it },
                    label = { Text("Preț / unitate") },
                    isError = unitPriceError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    supportingText = {
                        if (unitPriceError) Text("Prețul trebuie să fie > 0")
                    }
                )

                OutlinedTextField(
                    value = String.format("%.2f", total),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Total") }
                )
            }
        }
    )
}





