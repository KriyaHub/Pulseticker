package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChartTimeframe
import com.example.model.StockChartEngine
import com.example.model.StockItem
import com.example.ui.theme.PulseBorder
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.PulseNavyCard
import com.example.ui.theme.PulseNavyCardElevated
import com.example.ui.theme.PulseNavyDark
import com.example.ui.theme.SignalBuyBg
import com.example.ui.theme.SignalBuyText
import com.example.ui.theme.SignalHoldText
import com.example.ui.theme.SignalSell
import com.example.ui.theme.SignalSellBg
import com.example.ui.theme.SignalSellText
import com.example.ui.theme.Sma20Amber
import com.example.ui.theme.Sma50Violet
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TextTertiaryDark
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Interactive per-stock chart with 1D, 1W, 1M, 3M, 1Y, 5Y timeframes,
 * toggleable SMA 20 & SMA 50 moving average overlays, and touch scrubbing.
 */
@Composable
fun InteractiveStockChartCard(
    stock: StockItem,
    modifier: Modifier = Modifier
) {
    var selectedTimeframe by remember(stock.id) { mutableStateOf(ChartTimeframe.M3) }
    var showSma20 by remember(stock.id) { mutableStateOf(true) }
    var showSma50 by remember(stock.id) { mutableStateOf(true) }
    var scrubbedIndex by remember(stock.id, selectedTimeframe) { mutableStateOf<Int?>(null) }

    val series = remember(stock.id, selectedTimeframe, stock.price) {
        StockChartEngine.generateSeries(stock, selectedTimeframe)
    }

    // Clear scrub selection when timeframe changes
    LaunchedEffect(selectedTimeframe) {
        scrubbedIndex = null
    }

    val activePoint = scrubbedIndex?.let { series.points.getOrNull(it) }
    val displayPrice = activePoint?.price ?: series.currentPrice
    val displayDelta = displayPrice - series.openPrice
    val displayDeltaPct = if (series.openPrice == 0.0) 0.0 else (displayDelta / series.openPrice) * 100.0
    val isPositive = displayDelta >= 0.0
    val lineColor = if (isPositive) SignalBuyText else SignalSell

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("interactive_stock_chart_card"),
        shape = RoundedCornerShape(16.dp),
        color = PulseNavyDark,
        border = BorderStroke(1.dp, PulseBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Price Readout (live or scrubbed point)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${stock.currency}${formatPrice(displayPrice)}",
                        color = TextPrimaryDark,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val sign = if (displayDelta >= 0) "+" else ""
                    Text(
                        text = "$sign${formatPrice(displayDelta)} ($sign${String.format(Locale.US, "%.2f", displayDeltaPct)}%) • ${activePoint?.label ?: selectedTimeframe.periodTitle}",
                        color = if (isPositive) SignalBuyText else SignalSellText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Trend status badge derived from SMA 20 / SMA 50
                val trendColor = if (series.isBullishTrend) SignalBuyText else SignalSellText
                val trendBg = if (series.isBullishTrend) SignalBuyBg.copy(alpha = 0.7f) else SignalSellBg.copy(alpha = 0.7f)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = trendBg,
                    border = BorderStroke(1.dp, trendColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (series.isBullishTrend) "BULLISH MA" else "BEARISH MA",
                        color = trendColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // SMA 20 & SMA 50 Toggle Chips + Live Values
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val sma20Val = activePoint?.sma20 ?: series.latestSma20
                val sma50Val = activePoint?.sma50 ?: series.latestSma50

                SmaToggleChip(
                    label = "SMA 20",
                    valueText = sma20Val?.let { "${stock.currency}${formatCompactPrice(it)}" } ?: "--",
                    color = Sma20Amber,
                    selected = showSma20,
                    onClick = { showSma20 = !showSma20 },
                    testTag = "toggle_sma20",
                    modifier = Modifier.weight(1f)
                )

                SmaToggleChip(
                    label = "SMA 50",
                    valueText = sma50Val?.let { "${stock.currency}${formatCompactPrice(it)}" } ?: "--",
                    color = Sma50Violet,
                    selected = showSma50,
                    onClick = { showSma50 = !showSma50 },
                    testTag = "toggle_sma50",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Canvas Chart
            val points = series.points
            if (points.size >= 2) {
                val allVisibleValues = buildList {
                    points.forEach { pt ->
                        add(pt.price)
                        if (showSma20 && pt.sma20 != null) add(pt.sma20)
                        if (showSma50 && pt.sma50 != null) add(pt.sma50)
                    }
                }
                val rawMin = allVisibleValues.minOrNull() ?: 0.0
                val rawMax = allVisibleValues.maxOrNull() ?: 1.0
                val pad = ((rawMax - rawMin) * 0.08).coerceAtLeast(0.01)
                val chartMin = rawMin - pad
                val chartMax = rawMax + pad
                val chartRange = (chartMax - chartMin).coerceAtLeast(0.01)

                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .pointerInput(points.size) {
                                detectTapGestures(
                                    onPress = { offset ->
                                        val idx = ((offset.x / size.width.coerceAtLeast(1)) * (points.size - 1))
                                            .roundToInt()
                                            .coerceIn(0, points.size - 1)
                                        scrubbedIndex = idx
                                        tryAwaitRelease()
                                    }
                                )
                            }
                            .pointerInput(points.size) {
                                detectHorizontalDragGestures(
                                    onDragEnd = { /* keep selected point visible until tapped/reset */ },
                                    onDragCancel = { scrubbedIndex = null },
                                    onHorizontalDrag = { change, _ ->
                                        change.consume()
                                        val idx = ((change.position.x / size.width.coerceAtLeast(1)) * (points.size - 1))
                                            .roundToInt()
                                            .coerceIn(0, points.size - 1)
                                        scrubbedIndex = idx
                                    }
                                )
                            }
                            .testTag("stock_price_canvas")
                    ) {
                        val w = size.width
                        val h = size.height
                        val topPad = 10.dp.toPx()
                        val bottomPad = 10.dp.toPx()
                        val plotH = (h - topPad - bottomPad).coerceAtLeast(1f)
                        val stepX = w / (points.size - 1).coerceAtLeast(1)

                        fun yFor(value: Double): Float {
                            val norm = ((value - chartMin) / chartRange).toFloat().coerceIn(0f, 1f)
                            return topPad + plotH * (1f - norm)
                        }

                        // Subtle horizontal grid lines
                        val gridDash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        for (g in 0..3) {
                            val gy = topPad + (plotH * g / 3f)
                            drawLine(
                                color = PulseBorder.copy(alpha = 0.65f),
                                start = Offset(0f, gy),
                                end = Offset(w, gy),
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = gridDash
                            )
                        }

                        // Open baseline dashed reference
                        val openY = yFor(series.openPrice)
                        drawLine(
                            color = TextTertiaryDark.copy(alpha = 0.55f),
                            start = Offset(0f, openY),
                            end = Offset(w, openY),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )

                        // Price gradient fill + stroke path
                        val pricePath = Path()
                        val fillPath = Path()
                        points.forEachIndexed { idx, pt ->
                            val x = idx * stepX
                            val y = yFor(pt.price)
                            if (idx == 0) {
                                pricePath.moveTo(x, y)
                                fillPath.moveTo(x, h)
                                fillPath.lineTo(x, y)
                            } else {
                                pricePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }
                        fillPath.lineTo(w, h)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    lineColor.copy(alpha = 0.28f),
                                    lineColor.copy(alpha = 0.0f)
                                ),
                                startY = topPad,
                                endY = h
                            )
                        )

                        drawPath(
                            path = pricePath,
                            color = lineColor,
                            style = Stroke(
                                width = 2.2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )

                        // SMA 50 Overlay
                        if (showSma50) {
                            val sma50Path = Path()
                            var started = false
                            points.forEachIndexed { idx, pt ->
                                val v = pt.sma50 ?: return@forEachIndexed
                                val x = idx * stepX
                                val y = yFor(v)
                                if (!started) {
                                    sma50Path.moveTo(x, y)
                                    started = true
                                } else {
                                    sma50Path.lineTo(x, y)
                                }
                            }
                            if (started) {
                                drawPath(
                                    path = sma50Path,
                                    color = Sma50Violet,
                                    style = Stroke(
                                        width = 1.6.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
                                    )
                                )
                            }
                        }

                        // SMA 20 Overlay
                        if (showSma20) {
                            val sma20Path = Path()
                            var started = false
                            points.forEachIndexed { idx, pt ->
                                val v = pt.sma20 ?: return@forEachIndexed
                                val x = idx * stepX
                                val y = yFor(v)
                                if (!started) {
                                    sma20Path.moveTo(x, y)
                                    started = true
                                } else {
                                    sma20Path.lineTo(x, y)
                                }
                            }
                            if (started) {
                                drawPath(
                                    path = sma20Path,
                                    color = Sma20Amber,
                                    style = Stroke(
                                        width = 1.7.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }

                        // Crosshair indicator when user touches/drags
                        scrubbedIndex?.let { selIdx ->
                            val selPt = points[selIdx]
                            val sx = selIdx * stepX
                            val sy = yFor(selPt.price)
                            drawLine(
                                color = PulseCyan.copy(alpha = 0.75f),
                                start = Offset(sx, 0f),
                                end = Offset(sx, h),
                                strokeWidth = 1.dp.toPx()
                            )
                            drawCircle(
                                color = lineColor.copy(alpha = 0.35f),
                                radius = 9.dp.toPx(),
                                center = Offset(sx, sy)
                            )
                            drawCircle(
                                color = lineColor,
                                radius = 4.5.dp.toPx(),
                                center = Offset(sx, sy)
                            )
                        }
                    }

                    // High / Low corner tags on chart
                    Text(
                        text = "H ${stock.currency}${formatCompactPrice(series.periodHigh)}",
                        color = TextTertiaryDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 4.dp, top = 2.dp)
                    )
                    Text(
                        text = "L ${stock.currency}${formatCompactPrice(series.periodLow)}",
                        color = TextTertiaryDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 4.dp, bottom = 2.dp)
                    )
                }

                // Bottom X-Axis Labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = points.first().label, color = TextTertiaryDark, fontSize = 10.sp)
                    Text(text = points[points.size / 2].label, color = TextTertiaryDark, fontSize = 10.sp)
                    Text(text = points.last().label, color = TextTertiaryDark, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Timeframe Selector: 1D | 1W | 1M | 3M | 1Y | 5Y (48dp touch targets)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PulseNavyCard, RoundedCornerShape(12.dp))
                    .padding(horizontal = 2.dp, vertical = 2.dp)
                    .testTag("timeframe_selector_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChartTimeframe.entries.forEach { tf ->
                    val isSelected = tf == selectedTimeframe
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) PulseNavyCardElevated else Color.Transparent)
                            .clickable { selectedTimeframe = tf }
                            .padding(vertical = 10.dp)
                            .testTag("timeframe_btn_${tf.label.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tf.label,
                            color = if (isSelected) PulseCyan else TextSecondaryDark,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Moving Average Technical Summary Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = PulseNavyCard.copy(alpha = 0.75f),
                border = BorderStroke(0.5.dp, PulseBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = series.maCrossoverStatus,
                        color = if (series.isBullishTrend) SignalBuyText else SignalHoldText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Drag chart to scrub",
                        color = TextTertiaryDark,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SmaToggleChip(
    label: String,
    valueText: String,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) color.copy(alpha = 0.14f) else PulseNavyCard,
        border = BorderStroke(1.dp, if (selected) color else PulseBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(if (selected) color else TextTertiaryDark, CircleShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    color = if (selected) color else TextSecondaryDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = valueText,
                color = if (selected) TextPrimaryDark else TextTertiaryDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

private fun formatPrice(value: Double): String = String.format(Locale.US, "%,.2f", value)

private fun formatCompactPrice(value: Double): String =
    if (value >= 1000.0) String.format(Locale.US, "%,.0f", value) else String.format(Locale.US, "%.2f", value)
