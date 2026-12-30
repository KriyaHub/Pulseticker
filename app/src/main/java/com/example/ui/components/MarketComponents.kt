package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Market
import com.example.model.MarketIndex
import com.example.model.MarketSegment
import com.example.model.MarketSignal
import com.example.model.StockItem
import com.example.ui.SignalCounts
import com.example.ui.theme.MarketIndia
import com.example.ui.theme.MarketUS
import com.example.ui.theme.PulseBorder
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.PulseNavyCard
import com.example.ui.theme.PulseNavyCardElevated
import com.example.ui.theme.PulseNavyDark
import com.example.ui.theme.PulseTeal
import com.example.ui.theme.SignalBuy
import com.example.ui.theme.SignalBuyBg
import com.example.ui.theme.SignalBuyText
import com.example.ui.theme.SignalHold
import com.example.ui.theme.SignalHoldBg
import com.example.ui.theme.SignalHoldText
import com.example.ui.theme.SignalSell
import com.example.ui.theme.SignalSellBg
import com.example.ui.theme.SignalSellText
import com.example.ui.theme.SignalStrongBuy
import com.example.model.MarketSessionState
import com.example.model.MarketStatus
import com.example.ui.theme.MarketClosedRed
import com.example.ui.theme.MarketExtendedAmber
import com.example.ui.theme.MarketOpenGreen
import com.example.ui.theme.SignalTrim
import com.example.ui.theme.SignalTrimBg
import com.example.ui.theme.SignalTrimText
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TextTertiaryDark

/**
 * 1. Top Market Selector (US vs India)
 */
@Composable
fun MarketSelector(
    selectedMarket: Market,
    onMarketSelected: (Market) -> Unit,
    modifier: Modifier = Modifier,
    marketStatuses: Map<Market, MarketStatus> = emptyMap()
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("market_selector_surface"),
        shape = RoundedCornerShape(16.dp),
        color = PulseNavyDark,
        border = androidx.compose.foundation.BorderStroke(1.dp, PulseBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Market.entries.forEach { market ->
                val isSelected = market == selectedMarket
                val status = marketStatuses[market]
                val statusColor = when (status?.state) {
                    MarketSessionState.OPEN -> MarketOpenGreen
                    MarketSessionState.PRE_MARKET, MarketSessionState.AFTER_HOURS -> MarketExtendedAmber
                    MarketSessionState.CLOSED -> MarketClosedRed
                    null -> TextTertiaryDark
                }
                val statusShortLabel = when (status?.state) {
                    MarketSessionState.OPEN -> "OPEN"
                    MarketSessionState.PRE_MARKET -> "PRE"
                    MarketSessionState.AFTER_HOURS -> "AFTER"
                    MarketSessionState.CLOSED -> "CLOSED"
                    null -> null
                }

                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) PulseNavyCardElevated else Color.Transparent,
                    animationSpec = tween(200),
                    label = "marketBg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        if (market == Market.US) MarketUS else MarketIndia
                    } else Color.Transparent,
                    animationSpec = tween(200),
                    label = "marketBorder"
                )

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onMarketSelected(market) }
                        .testTag("market_tab_${market.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = bgColor,
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, borderColor) else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = market.flag,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = market.label,
                                color = if (isSelected) TextPrimaryDark else TextSecondaryDark,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (statusShortLabel != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(statusColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = statusShortLabel,
                                        color = statusColor,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.3.sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "•",
                                        color = TextTertiaryDark,
                                        fontSize = 9.sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = market.exchanges,
                                    color = TextTertiaryDark,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 2. Below US/India: Segments Category Options
 */
@Composable
fun SegmentsCategoryBar(
    selectedSegment: MarketSegment,
    onSegmentSelected: (MarketSegment) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SECTORS",
                color = TextTertiaryDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = selectedSegment.label,
                color = PulseCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("segments_horizontal_scroll"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MarketSegment.entries.forEach { segment ->
                val isSelected = segment == selectedSegment
                val chipBg = if (isSelected) PulseCyan.copy(alpha = 0.15f) else PulseNavyCard
                val chipBorder = if (isSelected) PulseCyan else PulseBorder
                val chipTextColor = if (isSelected) PulseCyan else TextSecondaryDark

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSegmentSelected(segment) }
                        .testTag("segment_chip_${segment.name.lowercase()}"),
                    shape = RoundedCornerShape(20.dp),
                    color = chipBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, chipBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(PulseCyan, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = segment.label,
                            color = chipTextColor,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

/**
 * 3. Below Segments: All Signal / Hold / Buy / Trim / Sell Options
 */
@Composable
fun SignalFilterBar(
    selectedSignal: MarketSignal,
    signalCounts: SignalCounts,
    onSignalSelected: (MarketSignal) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AI SIGNAL GUIDANCE",
                color = TextTertiaryDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = selectedSignal.description,
                color = TextSecondaryDark,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Signal Chips: All, Strong Buy, Buy, Hold, Trim, Sell
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("signals_horizontal_scroll"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Signal items in order: ALL, STRONG_BUY, BUY, HOLD, TRIM, SELL
            val signalOptions = listOf(
                MarketSignal.ALL,
                MarketSignal.STRONG_BUY,
                MarketSignal.BUY,
                MarketSignal.HOLD,
                MarketSignal.TRIM,
                MarketSignal.SELL
            )

            signalOptions.forEach { signal ->
                val isSelected = signal == selectedSignal
                val (colorAccent, count) = when (signal) {
                    MarketSignal.ALL -> Pair(PulseCyan, signalCounts.all)
                    MarketSignal.STRONG_BUY -> Pair(SignalStrongBuy, signalCounts.strongBuy)
                    MarketSignal.BUY -> Pair(SignalBuy, signalCounts.buy)
                    MarketSignal.HOLD -> Pair(SignalHold, signalCounts.hold)
                    MarketSignal.TRIM -> Pair(SignalTrim, signalCounts.trim)
                    MarketSignal.SELL -> Pair(SignalSell, signalCounts.sell)
                }

                val pillBg = if (isSelected) colorAccent.copy(alpha = 0.22f) else PulseNavyCard
                val pillBorder = if (isSelected) colorAccent else PulseBorder
                val textColor = if (isSelected) colorAccent else TextSecondaryDark

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSignalSelected(signal) }
                        .testTag("signal_filter_${signal.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = pillBg,
                    border = androidx.compose.foundation.BorderStroke(if (isSelected) 1.5.dp else 1.dp, pillBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Colored status dot
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(colorAccent, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = signal.label,
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Count badge
                        Surface(
                            shape = CircleShape,
                            color = if (isSelected) colorAccent.copy(alpha = 0.35f) else PulseNavyDark
                        ) {
                            Text(
                                text = "$count",
                                color = if (isSelected) colorAccent else TextTertiaryDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Real-time Indices Row
 */
@Composable
fun IndicesRow(
    indices: List<MarketIndex>,
    modifier: Modifier = Modifier,
    marketStatus: MarketStatus? = null
) {
    val isOpen = marketStatus?.isOpen ?: true
    val isExtended = marketStatus?.isExtended ?: false
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        indices.forEach { index ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PulseNavyCard,
                border = androidx.compose.foundation.BorderStroke(1.dp, PulseBorder),
                modifier = Modifier.width(155.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = index.name,
                            color = TextSecondaryDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    when {
                                        isOpen -> MarketOpenGreen
                                        isExtended -> MarketExtendedAmber
                                        else -> MarketClosedRed
                                    },
                                    CircleShape
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = index.value,
                        color = TextPrimaryDark,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = index.change,
                            color = if (index.isPositive) SignalBuyText else SignalSellText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!isOpen && !isExtended) {
                            Text(
                                text = "CLOSE",
                                color = TextTertiaryDark,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Signal Badge (Buy / Hold / Trim / Sell)
 */
@Composable
fun SignalBadge(
    signal: MarketSignal,
    confidence: Int,
    modifier: Modifier = Modifier
) {
    val (badgeBg, badgeText, strokeColor) = when (signal) {
        MarketSignal.STRONG_BUY -> Triple(SignalBuyBg, SignalBuyText, SignalStrongBuy)
        MarketSignal.BUY -> Triple(SignalBuyBg.copy(alpha = 0.8f), SignalBuyText, SignalBuy)
        MarketSignal.HOLD -> Triple(SignalHoldBg, SignalHoldText, SignalHold)
        MarketSignal.TRIM -> Triple(SignalTrimBg, SignalTrimText, SignalTrim)
        MarketSignal.SELL -> Triple(SignalSellBg, SignalSellText, SignalSell)
        MarketSignal.ALL -> Triple(PulseNavyCard, PulseCyan, PulseBorder)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = badgeBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, strokeColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(strokeColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = signal.label.uppercase(),
                color = badgeText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$confidence%",
                color = badgeText.copy(alpha = 0.85f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Mini Canvas Sparkline for stock pulse visualization
 */
@Composable
fun MiniPulseSparkline(
    points: List<Float>,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val lineColor = if (isPositive) SignalBuyText else SignalSell
    val gradientColors = if (isPositive) {
        listOf(SignalBuyText.copy(alpha = 0.35f), SignalBuyText.copy(alpha = 0.0f))
    } else {
        listOf(SignalSell.copy(alpha = 0.35f), SignalSell.copy(alpha = 0.0f))
    }

    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val width = size.width
        val height = size.height

        val minVal = points.minOrNull() ?: 0f
        val maxVal = points.maxOrNull() ?: 1f
        val range = if (maxVal - minVal == 0f) 1f else maxVal - minVal

        val stepX = width / (points.size - 1)
        val strokePath = Path()
        val fillPath = Path()

        points.forEachIndexed { index, value ->
            val x = index * stepX
            val normalized = (value - minVal) / range
            val y = height - (normalized * (height * 0.8f)) - (height * 0.1f)

            if (index == 0) {
                strokePath.moveTo(x, y)
                fillPath.moveTo(x, height)
                fillPath.lineTo(x, y)
            } else {
                strokePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }

        fillPath.lineTo(width, height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(gradientColors, startY = 0f, endY = height)
        )
        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

/**
 * Stock Card in Market Feed
 */
@Composable
fun StockCard(
    stock: StockItem,
    onCardClick: () -> Unit,
    onWatchlistClick: () -> Unit,
    onAlertClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCardClick() }
            .testTag("stock_card_${stock.symbol}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PulseNavyCard),
        border = androidx.compose.foundation.BorderStroke(1.dp, PulseBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row: Symbol, Exchange badge, Segment, Actions (Watchlist, Alert)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = stock.symbol,
                        color = TextPrimaryDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = PulseNavyDark,
                        border = androidx.compose.foundation.BorderStroke(0.5.dp, PulseBorder)
                    ) {
                        Text(
                            text = stock.exchange,
                            color = TextTertiaryDark,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• ${stock.segment.label}",
                        color = TextSecondaryDark,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Action Icons (ensuring 48dp minimum touch target)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onWatchlistClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_watchlist_${stock.symbol}")
                    ) {
                        Icon(
                            imageVector = if (stock.isWatchlisted) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (stock.isWatchlisted) "Remove from watchlist" else "Add to watchlist",
                            tint = if (stock.isWatchlisted) Color(0xFFFFD700) else TextTertiaryDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onAlertClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_alert_${stock.symbol}")
                    ) {
                        Icon(
                            imageVector = if (stock.hasAlert) Icons.Filled.Notifications else Icons.Filled.NotificationsNone,
                            contentDescription = "Price alert",
                            tint = if (stock.hasAlert) PulseCyan else TextTertiaryDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = stock.name,
                color = TextSecondaryDark,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Middle Row: Price & Change on left, Sparkline in center, Signal Badge on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Price & Change
                Column(modifier = Modifier.weight(1.1f)) {
                    Text(
                        text = stock.formattedPrice,
                        color = TextPrimaryDark,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stock.formattedChange,
                        color = if (stock.isPositive) SignalBuyText else SignalSellText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Sparkline
                MiniPulseSparkline(
                    points = stock.sparkline,
                    isPositive = stock.isPositive,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .padding(horizontal = 6.dp)
                )

                // Signal Badge
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    SignalBadge(
                        signal = stock.signal,
                        confidence = stock.signalConfidence
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Target ${stock.currency}${String.format("%,.1f", stock.targetPrice)}",
                        color = TextTertiaryDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // AI Snippet Footer
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = PulseNavyDark.copy(alpha = 0.7f),
                border = androidx.compose.foundation.BorderStroke(0.5.dp, PulseBorder.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "AI PULSE:",
                        color = PulseCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stock.aiSummary,
                        color = TextSecondaryDark,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
