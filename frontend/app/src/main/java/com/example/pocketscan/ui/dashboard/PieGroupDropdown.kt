package com.example.pocketscan.ui.dashboard

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
fun PieGroupDropdown(
    selected: PieGroupBy,
    onSelected: (PieGroupBy) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier
        ) {
            Text(
                when (selected) {
                    PieGroupBy.CATEGORY -> "Grupează după categorie"
                    PieGroupBy.MERCHANT -> "Grupează după magazin"
                }
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Categorie") },
                onClick = {
                    onSelected(PieGroupBy.CATEGORY)
                    expanded = false
                }
            )

            DropdownMenuItem(
                text = { Text("Magazin") },
                onClick = {
                    onSelected(PieGroupBy.MERCHANT)
                    expanded = false
                }
            )
        }
    }
}
