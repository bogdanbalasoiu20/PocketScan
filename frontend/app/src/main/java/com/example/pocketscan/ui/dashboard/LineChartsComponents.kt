package com.example.pocketscan.ui.dashboard

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pocketscan.domain.model.MonthlyTotal
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

// --- SELECTOR DE PERIOADĂ (Neschimbat) ---
@Composable
fun TimeRangeSelector(
    selected: Int,
    onSelected: (Int) -> Unit
) {
    val options = listOf(3, 6, 12)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                RoundedCornerShape(12.dp)
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { months ->
            val isSelected = selected == months
            val containerColor = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent
            val textColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            val shadow = if (isSelected) 2.dp else 0.dp

            Surface(
                onClick = { onSelected(months) },
                shape = RoundedCornerShape(8.dp),
                color = containerColor,
                shadowElevation = shadow,
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$months Months",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor
                    )
                }
            }
        }
    }
}

// --- GRAFICUL LINIAR INTERACTIV ---
@Composable
fun NativeLineChart(
    data: List<MonthlyTotal>,
    modifier: Modifier = Modifier
) {
    val graphColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface // Pentru textul din tooltip

    // Stare pentru punctul selectat (Indexul din listă)
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    val labels = remember(data) {
        data.map {
            Month.of(it.month).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
        }
    }

    val circleRadius = 4.dp
    val strokeWidth = 3.dp

    // Configurare Paint pentru Textul din Tooltip (Android Native)
    val density = LocalDensity.current
    val textPaint = remember(density) {
        Paint().apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = density.run { 12.sp.toPx() }
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Column(modifier = modifier) {

        Canvas(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(data) {
                    detectTapGestures { tapOffset ->
                        // LOGICA DE DETECTARE TAP
                        // 1. Calculăm pasul pe axa X
                        val xStep = size.width / (data.size - 1).coerceAtLeast(1)

                        // 2. Găsim cel mai apropiat index
                        // Împărțim poziția atingerii la lățimea unui pas și rotunjim
                        val index = (tapOffset.x / xStep).roundToInt()

                        // 3. Validăm indexul și actualizăm starea
                        if (index in data.indices) {
                            // Dacă apăsăm din nou pe același punct, îl deselectăm (toggle)
                            // Sau poți lăsa doar selectarea directă. Aici am făcut toggle:
                            selectedIndex = if (selectedIndex == index) null else index
                        }
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val bottomPadding = (circleRadius + strokeWidth).toPx()
            val chartHeight = height - bottomPadding

            val maxVal = data.maxOfOrNull { it.total }?.toFloat() ?: 1f
            val xStep = width / (data.size - 1).coerceAtLeast(1)

            // Calculăm coordonatele punctelor
            val points = data.mapIndexed { index, item ->
                val x = index * xStep
                val y = chartHeight - ((item.total.toFloat() / maxVal) * chartHeight)
                Offset(x, y)
            }

            // 1. Desenăm Graficul (Linii și Gradient) - identic cu înainte
            val strokePath = Path().apply {
                if (points.isNotEmpty()) {
                    moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.size - 1) {
                        val p1 = points[i]
                        val p2 = points[i + 1]
                        val controlPoint1 = Offset((p1.x + p2.x) / 2f, p1.y)
                        val controlPoint2 = Offset((p1.x + p2.x) / 2f, p2.y)
                        cubicTo(controlPoint1.x, controlPoint1.y, controlPoint2.x, controlPoint2.y, p2.x, p2.y)
                    }
                }
            }

            val fillPath = Path().apply {
                addPath(strokePath)
                lineTo(points.last().x, chartHeight + bottomPadding)
                lineTo(points.first().x, chartHeight + bottomPadding)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(graphColor.copy(alpha = 0.3f), graphColor.copy(alpha = 0.0f)),
                    startY = 0f,
                    endY = chartHeight
                )
            )

            drawPath(
                path = strokePath,
                color = graphColor,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // 2. Desenăm punctele normale
            points.forEach { point ->
                drawCircle(color = Color.Black, radius = circleRadius.toPx(), center = point)
                drawCircle(color = graphColor, radius = circleRadius.toPx(), center = point, style = Stroke(width = 2.dp.toPx()))
            }

            // 3. DESENĂM TOOLTIP-ul PENTRU PUNCTUL SELECTAT
            selectedIndex?.let { index ->
                if (index < points.size) {
                    val selectedPoint = points[index]
                    val amount = data[index].total
                    val labelText = "${amount.toInt()} Lei"

                    // A. Highlight la punct (cerc mai mare)
                    drawCircle(
                        color = graphColor.copy(alpha = 0.3f),
                        radius = 12.dp.toPx(),
                        center = selectedPoint
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 6.dp.toPx(),
                        center = selectedPoint
                    )
                    drawCircle(
                        color = graphColor,
                        radius = 6.dp.toPx(),
                        center = selectedPoint,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // B. Cutiuța Tooltip-ului
                    val padding = 8.dp.toPx()
                    val textWidth = textPaint.measureText(labelText)
                    val boxWidth = textWidth + (padding * 2)
                    val boxHeight = 30.dp.toPx()

                    // Poziționăm cutia deasupra punctului
                    // Facem clamp la X ca să nu iasă din ecran la stânga sau dreapta
                    var boxLeft = selectedPoint.x - (boxWidth / 2)
                    val boxTop = selectedPoint.y - boxHeight - 15.dp.toPx() // 15dp deasupra punctului

                    // Asigurăm că nu iese din ecran
                    if (boxLeft < 0) boxLeft = 0f
                    if (boxLeft + boxWidth > width) boxLeft = width - boxWidth

                    drawRoundRect(
                        color = Color(0xFF2D2D2D), // Gri închis (aproape negru)
                        topLeft = Offset(boxLeft, boxTop),
                        size = Size(boxWidth, boxHeight),
                        cornerRadius = CornerRadius(8.dp.toPx())
                    )

                    // C. Textul Sumă (folosind Native Canvas)
                    drawContext.canvas.nativeCanvas.drawText(
                        labelText,
                        boxLeft + (boxWidth / 2), // Centrat pe X în cutie
                        boxTop + (boxHeight / 2) - ((textPaint.descent() + textPaint.ascent()) / 2), // Centrat vertical optic
                        textPaint
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { index, label ->
                // Highlight la textul lunii dacă e selectată
                val isSelected = index == selectedIndex
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) graphColor else labelColor, // Culoare diferită dacă e selectat
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}