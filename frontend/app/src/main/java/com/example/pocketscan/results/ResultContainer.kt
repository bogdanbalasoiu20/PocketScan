package com.example.pocketscan.results

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.pocketscan.network.dto.OcrResponse
import com.example.pocketscan.ui.results.ReceiptResultScreen
import com.example.pocketscan.viewmodel.OcrViewModel

@Composable
fun ResultContainer(
    loading: Boolean,
    result: OcrResponse?,
    imageId: String,
    onBack: () -> Unit,
    viewModel: OcrViewModel
) {
    when {
        loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        result != null -> {
            ReceiptResultScreen(
                data = result,
                onBack = onBack,

                onSaveReceipt = { items ->
                    viewModel.saveCurrentReceipt(
                        imageId = imageId,
                        items = items
                    )
                },

                onSaveCorrections = { corrections ->
                    viewModel.submitCorrections(corrections)
                }
            )

        }


        else -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No data received", color = Color.Red)
            }
        }
    }
}
