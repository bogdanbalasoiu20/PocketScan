package com.example.pocketscan.ui.results

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pocketscan.network.dto.OcrResponse
import com.example.pocketscan.network.dto.OcrItem
import com.example.pocketscan.network.dto.CategoryCorrection
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptResultScreen(
    data: OcrResponse,
    onBack: () -> Unit,

    onSaveReceipt: suspend () -> Boolean,

    onSaveCorrections: suspend (List<CategoryCorrection>) -> Boolean
) {
    val itemsToReview = remember(data) { data.items.filter { it.needs_review } }

    val edits = remember(data) { mutableStateMapOf<String, String>() }
    val scope = rememberCoroutineScope()

    var saving by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan result") },
                navigationIcon = { IconButton(onClick = onBack) { Text("< Back") } }
            )
        },
        bottomBar = {
            Column(Modifier.padding(16.dp)) {

                if (saveMessage != null) {
                    Text(saveMessage!!, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        scope.launch {
                            saving = true
                            saveMessage = null

                            val corrections = itemsToReview.mapNotNull { item ->
                                val chosen = edits[item.name] ?: item.category ?: ""
                                if (chosen.isBlank()) null
                                else CategoryCorrection(
                                    product_name = item.name,
                                    chosen_category = chosen
                                )
                            }

                            val savedLocally = onSaveReceipt()

                            val correctionsOk =
                                if (corrections.isNotEmpty())
                                    onSaveCorrections(corrections)
                                else true

                            saving = false

                            saveMessage = when {
                                savedLocally && correctionsOk ->
                                    "Bonul a fost salvat. Mulțumim pentru feedback!"
                                savedLocally && !correctionsOk ->
                                    "Bonul a fost salvat, dar corecțiile nu au putut fi trimise."
                                else ->
                                    "Bonul NU a putut fi salvat."
                            }
                        }
                    },
                    enabled = !saving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (saving) Text("Se salvează...") else Text("Salvează")
                }
            }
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

            if (itemsToReview.isEmpty()) {
                Text(
                    "Nu sunt produse de verificat.\nToate au fost clasificate automat.",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Text(
                    "Produse care au nevoie de verificare:",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(
                        count = data.items.size,
                        key = { idx -> data.items[idx].name }
                    ) { i ->
                        val item = data.items[i]
                        val editable = item.category_confidence < 0.55

                        ReviewableItemCard(
                            item = item,
                            editable = editable,
                            onCategorySelected = { category ->
                                edits[item.name] = category
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewableItemCard(
    item: OcrItem,
    editable: Boolean,
    onCategorySelected: (String) -> Unit
)
{
    val allCategories = listOf(
        "alcool",
        "bauturi",
        "lactate",
        "sosuri_condimente",
        "snacks",
        "alta"
    )

    var expanded by remember { mutableStateOf(false) }
    var selectedCategory by remember(item.category) { mutableStateOf(item.category ?: "") }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(item.name, style = MaterialTheme.typography.titleMedium)
            Text("Qty: ${item.qty}")
            Text("Unit price: ${item.unit_price}")
            Text("Total: ${item.total_price}")
            Text(
                "Model confidence: ${(item.category_confidence * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Categorie") },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    allCategories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                selectedCategory = category
                                expanded = false
                                onCategorySelected(category)
                            }
                        )
                    }
                }
            }
        }
    }
}
