package com.example.pocketscan.ui.results

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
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
    onSaveReceipt: suspend (List<OcrItem>) -> Boolean,
    onSaveCorrections: suspend (List<CategoryCorrection>) -> Boolean
) {
    var editedItems by remember(data) {
        mutableStateOf(data.items)
    }

    var itemBeingEdited by remember { mutableStateOf<OcrItem?>(null) }

    val itemsToReview = remember(editedItems) {
        editedItems.filter { it.needs_review }
    }

    val edits = remember(data) { mutableStateMapOf<String, String>() }
    val scope = rememberCoroutineScope()

    var saving by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf<String?>(null) }

    val itemKeys = remember(editedItems) {
        editedItems.mapIndexed { index, item ->
            "${item.name}_${item.qty}_${item.unit_price}_$index"
        }
    }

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

                            val corrections = editedItems.mapNotNull { item ->
                                val chosen = edits[item.name] ?: return@mapNotNull null

                                if (chosen == item.category) return@mapNotNull null

                                CategoryCorrection(
                                    product_name = item.name,
                                    chosen_category = chosen
                                )
                            }


                            val savedLocally = onSaveReceipt(editedItems)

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

            if (!data.merchant.isNullOrBlank()) {
                Text(
                    text = "Magazin: ${data.merchant}",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
            }

            Text("Data: ${data.date ?: "Unknown"}")
            Spacer(Modifier.height(16.dp))

            // TITLU LISTĂ PRODUSE (mereu vizibil)
            Text(
                text = "Produse:",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))

            // LISTA DE PRODUSE – MEREU AFIȘATĂ
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(
                    count = editedItems.size,
                    key = { idx -> itemKeys[idx] }
                ) { i ->
                    val item = editedItems[i]
                    val editable = item.needs_review

                    ReviewableItemCard(
                        item = item,
                        editable = editable,
                        onEdit = { itemBeingEdited = it },
                        onCategorySelected = { category ->
                            edits[item.name] = category
                        }
                    )
                }
            }

            // MESAJ INFORMATIV (NU BLOCARE)
            if (itemsToReview.isEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Toate produsele au fost clasificate automat",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            itemBeingEdited?.let { item ->
                EditOcrItemDialog(
                    item = item,
                    onDismiss = { itemBeingEdited = null },
                    onSave = { updated ->
                        editedItems = editedItems.map {
                            if (it.name == item.name) updated else it
                        }
                        itemBeingEdited = null
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewableItemCard(
    item: OcrItem,
    editable: Boolean,
    onEdit: (OcrItem) -> Unit,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                IconButton(onClick = { onEdit(item) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit product")
                }
            }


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
