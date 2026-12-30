package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import com.example.ui.AppNavTab
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Market
import com.example.model.MarketSegment
import com.example.model.MarketSignal
import com.example.ui.MarketViewModel
import com.example.ui.components.IndicesRow
import com.example.ui.components.MarketSelector
import com.example.ui.components.SegmentsCategoryBar
import com.example.ui.components.SignalFilterBar
import com.example.ui.components.StockCard
import com.example.ui.theme.PulseBorder
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.PulseNavyCard
import com.example.ui.theme.PulseNavyDark
import com.example.ui.theme.PulseNavyDeep
import com.example.ui.theme.PulseTeal
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.model.MarketSessionState
import com.example.ui.theme.MarketClosedRed
import com.example.ui.theme.MarketExtendedAmber
import com.example.ui.theme.MarketOpenGreen
import com.example.ui.theme.TextTertiaryDark

@Composable
fun MarketsScreen(
    viewModel: MarketViewModel,
    modifier: Modifier = Modifier
) {
    val selectedMarket by viewModel.selectedMarket.collectAsState()
    val selectedSegment by viewModel.selectedSegment.collectAsState()
    val selectedSignal by viewModel.selectedSignal.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredStocks by viewModel.filteredStocks.collectAsState()
    val signalCounts by viewModel.signalCounts.collectAsState()
    val indices by viewModel.indices.collectAsState()
    val marketStatuses by viewModel.marketStatuses.collectAsState()
    val selectedMarketStatus by viewModel.selectedMarketStatus.collectAsState()
    val selectedStockForDetail by viewModel.selectedStockForDetail.collectAsState()

    var isSearchExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PulseNavyDeep)
            .testTag("markets_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // 1. Top Brand Header
            item(key = "header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PulseCyan.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PulseCyan)
                            ) {
                                Box(
                                    modifier = Modifier.padding(6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingUp,
                                        contentDescription = null,
                                        tint = PulseCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Market Pulse",
                                    color = TextPrimaryDark,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                                val statusColor = when (selectedMarketStatus.state) {
                                    MarketSessionState.OPEN -> MarketOpenGreen
                                    MarketSessionState.PRE_MARKET, MarketSessionState.AFTER_HOURS -> MarketExtendedAmber
                                    MarketSessionState.CLOSED -> MarketClosedRed
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(statusColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "${selectedMarketStatus.badgeText} • ${selectedMarketStatus.detailText}",
                                        color = statusColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.3.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.setTab(AppNavTab.AI_ASK) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_header_ai_ask")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Ask AI Copilot",
                                    tint = PulseCyan
                                )
                            }

                            IconButton(
                                onClick = {
                                    isSearchExpanded = !isSearchExpanded
                                    if (!isSearchExpanded) viewModel.setSearchQuery("")
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_search_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isSearchExpanded) Icons.Default.Clear else Icons.Default.Search,
                                    contentDescription = "Search stocks",
                                    tint = if (isSearchExpanded) PulseCyan else TextSecondaryDark
                                )
                            }
                        }
                    }

                    // Search input if expanded
                    AnimatedVisibility(visible = isSearchExpanded, enter = fadeIn(), exit = fadeOut()) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_text_field"),
                                placeholder = {
                                    Text(
                                        text = "Search ticker or company (e.g. NVDA, RELIANCE, AAPL)...",
                                        fontSize = 13.sp,
                                        color = TextTertiaryDark
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = PulseNavyCard,
                                    unfocusedContainerColor = PulseNavyDark,
                                    focusedBorderColor = PulseCyan,
                                    unfocusedBorderColor = PulseBorder,
                                    focusedTextColor = TextPrimaryDark,
                                    unfocusedTextColor = TextPrimaryDark
                                )
                            )
                        }
                    }
                }
            }

            // 2. Real-time Market Indices
            item(key = "indices") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    IndicesRow(
                        indices = indices,
                        marketStatus = selectedMarketStatus
                    )
                }
            }

            // 3. User Requested: US / INDIA OPTIONS
            item(key = "market_selector") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    MarketSelector(
                        selectedMarket = selectedMarket,
                        onMarketSelected = { viewModel.selectMarket(it) },
                        marketStatuses = marketStatuses
                    )
                }
            }

            // 4. User Requested: BELOW US/INDIA -> SEGMENTS CATEGORY OPTIONS
            item(key = "segments_category") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    SegmentsCategoryBar(
                        selectedSegment = selectedSegment,
                        onSegmentSelected = { viewModel.selectSegment(it) }
                    )
                }
            }

            // 5. User Requested: BELOW SEGMENTS -> ALL SIGNAL / HOLD / BUY / TRIM OPTIONS
            item(key = "signal_filters") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    SignalFilterBar(
                        selectedSignal = selectedSignal,
                        signalCounts = signalCounts,
                        onSignalSelected = { viewModel.selectSignal(it) }
                    )
                }
            }

            // Filter Active Status & Count Banner
            item(key = "active_filter_status") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DISCOVERED (${filteredStocks.size} ASSETS)",
                        color = TextTertiaryDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )

                    if (selectedSegment != MarketSegment.ALL || selectedSignal != MarketSignal.ALL || searchQuery.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PulseNavyCard,
                            border = androidx.compose.foundation.BorderStroke(1.dp, PulseBorder),
                            modifier = Modifier.testTag("btn_reset_filters")
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .clickable {
                                        viewModel.selectSegment(MarketSegment.ALL)
                                        viewModel.selectSignal(MarketSignal.ALL)
                                        viewModel.setSearchQuery("")
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = PulseCyan,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Reset Filters",
                                    color = PulseCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // 6. Stock Cards List
            if (filteredStocks.isEmpty()) {
                item(key = "empty_state") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = PulseNavyCard,
                        border = androidx.compose.foundation.BorderStroke(1.dp, PulseBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TextTertiaryDark,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Stocks Found",
                                color = TextPrimaryDark,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "No tickers match segment '${selectedSegment.label}' with signal '${selectedSignal.label}'. Try resetting filters.",
                                color = TextSecondaryDark,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    viewModel.selectSegment(MarketSegment.ALL)
                                    viewModel.selectSignal(MarketSignal.ALL)
                                    viewModel.setSearchQuery("")
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = PulseNavyDeep)
                            ) {
                                Text(text = "Show All Assets", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(
                    items = filteredStocks,
                    key = { it.id }
                ) { stock ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        StockCard(
                            stock = stock,
                            onCardClick = { viewModel.openStockDetail(stock) },
                            onWatchlistClick = { viewModel.toggleWatchlist(stock.id) },
                            onAlertClick = { viewModel.toggleAlert(stock.id) }
                        )
                    }
                }
            }
        }

        // Stock Detail Modal Sheet
        selectedStockForDetail?.let { stock ->
            StockDetailSheet(
                stock = stock,
                onDismiss = { viewModel.closeStockDetail() },
                onToggleWatchlist = { viewModel.toggleWatchlist(stock.id) },
                onToggleAlert = { viewModel.toggleAlert(stock.id) },
                onSetAlert = { targetPrice -> viewModel.createPriceAlert(stock, targetPrice) },
                onAskAi = { viewModel.askAboutStock(stock) }
            )
        }
    }
}
