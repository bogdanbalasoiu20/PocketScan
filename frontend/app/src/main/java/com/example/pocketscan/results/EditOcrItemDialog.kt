package com.example.pocketscan.ui.results

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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

    val qtyError = qty == null || qty <= 0
    val unitPriceError = unitPrice == null || unitPrice < 0
    val isValid = !qtyError && !unitPriceError && name.isNotBlank()

    val total = if (isValid) qty!! * unitPrice!! else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editează produsul") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nume produs") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        label = { Text("Cantitate") },
                        isError = qtyError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = unitPriceText,
                        onValueChange = { unitPriceText = it },
                        label = { Text("Preț/buc") },
                        isError = unitPriceError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        suffix = { Text("RON") }
                    )
                }

                if (qtyError || unitPriceError) {
                    Text(
                        text = "Verifică valorile introduse (trebuie să fie > 0)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Divider()

                OutlinedTextField(
                    value = String.format("%.2f RON", total),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Total Calculat") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        Icon(Icons.Outlined.Calculate, contentDescription = null)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    ),
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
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
        }
    )
}