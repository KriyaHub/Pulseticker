package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MarketSignal
import com.example.model.StockItem
import com.example.ui.components.MiniPulseSparkline
import com.example.ui.components.SignalBadge
import com.example.ui.theme.PulseBorder
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.PulseNavyCard
import com.example.ui.theme.PulseNavyCardElevated
import com.example.ui.theme.PulseNavyDark
import com.example.ui.theme.PulseNavyDeep
import com.example.ui.theme.PulseTeal
import com.example.ui.theme.SignalBuyText
import com.example.ui.theme.SignalSellText
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TextTertiaryDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockDetailSheet(
    stock: StockItem,
    onDismiss: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onToggleAlert: () -> Unit,
    onSetAlert: (String) -> Unit,
    onAskAi: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAlertDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PulseNavyDeep,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(PulseBorder, RoundedCornerShape(2.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .testTag("stock_detail_sheet")
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stock.symbol,
                            color = TextPrimaryDark,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = PulseNavyCardElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, PulseBorder)
                        ) {
                            Text(
                                text = "${stock.market.flag} ${stock.exchange}",
                                color = PulseCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = stock.name,
                        color = TextSecondaryDark,
                        fontSize = 14.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close sheet",
                        tint = TextSecondaryDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Price & Sparkline
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = PulseNavyDark,
                border = androidx.compose.foundation.BorderStroke(1.dp, PulseBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = stock.formattedPrice,
                            color = TextPrimaryDark,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stock.formattedChange,
                            color = if (stock.isPositive) SignalBuyText else SignalSellText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    MiniPulseSparkline(
                        points = stock.sparkline,
                        isPositive = stock.isPositive,
                        modifier = Modifier
                            .width(130.dp)
                            .height(50.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Signal Recommendation Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = PulseNavyCard,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, PulseCyan.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(PulseCyan, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AI SIGNAL RECOMMENDATION",
                                color = PulseCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        SignalBadge(signal = stock.signal, confidence = stock.signalConfidence)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Target & Projected Return
                    val upsidePercent = ((stock.targetPrice - stock.price) / stock.price) * 100
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "12M Target Price",
                                color = TextTertiaryDark,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "${stock.currency}${String.format("%,.2f", stock.targetPrice)}",
                                color = TextPrimaryDark,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Implied Upside",
                                color = TextTertiaryDark,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "${if (upsidePercent >= 0) "+" else ""}${String.format("%.1f", upsidePercent)}%",
                                color = if (upsidePercent >= 0) SignalBuyText else SignalSellText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "RSI Momentum",
                                color = TextTertiaryDark,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "${stock.rsi} / 100",
                                color = PulseCyan,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stock.aiSummary,
                        color = TextPrimaryDark.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Key Growth Catalysts:",
                        color = PulseTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    stock.catalysts.forEach { catalyst ->
                        Row(
                            modifier = Modifier.padding(vertical = 2.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(text = "•", color = PulseTeal, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = catalyst, color = TextSecondaryDark, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fundamental Key Metrics
            Text(
                text = "KEY METRICS",
                color = TextTertiaryDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = PulseNavyDark,
                border = androidx.compose.foundation.BorderStroke(1.dp, PulseBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricItem(label = "Market Cap", value = stock.marketCap)
                        MetricItem(label = "P/E Ratio", value = if (stock.peRatio > 0) String.format("%.1f", stock.peRatio) else "N/A")
                        MetricItem(label = "Volume", value = stock.volume)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricItem(label = "52W High", value = "${stock.currency}${stock.high52}")
                        MetricItem(label = "52W Low", value = "${stock.currency}${stock.low52}")
                        MetricItem(label = "Segment", value = stock.segment.label)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleWatchlist,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_detail_watchlist"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (stock.isWatchlisted) Color(0xFFFFD700) else TextPrimaryDark
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (stock.isWatchlisted) Color(0xFFFFD700) else PulseBorder
                    )
                ) {
                    Icon(
                        imageVector = if (stock.isWatchlisted) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (stock.isWatchlisted) "In Watchlist" else "Add Watchlist",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onToggleAlert,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_detail_alert"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (stock.hasAlert) PulseCyan.copy(alpha = 0.2f) else PulseCyan,
                        contentColor = if (stock.hasAlert) PulseCyan else PulseNavyDeep
                    )
                ) {
                    Icon(
                        imageVector = if (stock.hasAlert) Icons.Filled.Notifications else Icons.Filled.NotificationsNone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (stock.hasAlert) "Alert Set" else "Create Alert",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onAskAi,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_detail_ask_ai"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PulseTeal,
                    contentColor = PulseNavyDeep
                )
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ask AI Copilot about ${stock.symbol}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String) {
    Column {
        Text(text = label, color = TextTertiaryDark, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = TextPrimaryDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
