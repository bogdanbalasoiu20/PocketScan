package com.example.pocketscan.ui.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
    val totals by viewModel.totals.collectAsState()
    val groupBy by viewModel.groupBy.collectAsState()

    LaunchedEffect(Unit) {
        val now = LocalDate.now()
        viewModel.load(now.year, now.monthValue)
    }

    Column(modifier = Modifier.padding(16.dp)) {

        Text(
            text = "Expenses breakdown",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(12.dp))

        PieGroupDropdown(
            selected = groupBy,
            onSelected = { viewModel.setGroupBy(it) }
        )

        Spacer(Modifier.height(16.dp))

        CategoryPieSection(
            data = totals,
            onCategorySelected = { value ->
                // value = categorie SAU merchant
                navController.navigate("history?merchant=$value")
            }
        )
    }
}


