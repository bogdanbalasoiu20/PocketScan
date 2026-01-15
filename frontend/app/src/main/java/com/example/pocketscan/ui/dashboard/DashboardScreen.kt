package com.example.pocketscan.ui.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pocketscan.viewmodel.DashboardViewModel
import java.time.LocalDate



@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    navController: NavController
) {
    val categoryTotals by viewModel.categoryTotals.collectAsState()

    LaunchedEffect(Unit) {
        val now = LocalDate.now()
        viewModel.loadCategoryTotals(
            year = now.year,
            month = now.monthValue
        )
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Expenses by category",
            style = MaterialTheme.typography.titleMedium
        )

        CategoryPieSection(
            data = categoryTotals,
            onCategorySelected = { category ->
                navController.navigate("history?category=$category")
            }
        )
    }
}

