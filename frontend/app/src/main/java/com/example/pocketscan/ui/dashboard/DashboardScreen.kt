package com.example.pocketscan.ui.dashboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.pocketscan.viewmodel.DashboardViewModel
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    navController: NavController
) {
    val groupBy by viewModel.groupBy.collectAsState()
    val totals by viewModel.totals.collectAsState()

    val pagerState = rememberPagerState { 2 }

    LaunchedEffect(Unit) {
        val now = LocalDate.now()
        viewModel.load(now.year, now.monthValue)
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Text(
            text = "Dashboard",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )

        PagerIndicator(
            pageCount = 2,
            currentPage = pagerState.currentPage
        )

        Spacer(Modifier.height(8.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->

            when (page) {
                0 -> {
                    PieDashboardPage(
                        groupBy = groupBy,
                        totals = totals,
                        onGroupByChange = { viewModel.setGroupBy(it) },
                        onMerchantClick =
                            if (groupBy == PieGroupBy.MERCHANT) {
                                { merchant ->
                                    navController.navigate(
                                        "history?merchant=$merchant"
                                    )
                                }
                            } else null
                    )
                }

                1 -> {
                    LineChartDashboardPage(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}



@Composable
private fun PagerIndicator(
    pageCount: Int,
    currentPage: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        repeat(pageCount) { index ->
            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .size(if (index == currentPage) 8.dp else 6.dp)
                    .background(
                        color = if (index == currentPage)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        shape = CircleShape
                    )
            )
        }
    }
}


