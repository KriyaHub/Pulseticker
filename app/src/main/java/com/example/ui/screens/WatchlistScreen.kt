package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppNavTab
import com.example.ui.MarketViewModel
import com.example.ui.components.MarketSelector
import com.example.ui.components.StockCard
import com.example.ui.theme.PulseBorder
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.PulseNavyCard
import com.example.ui.theme.PulseNavyDeep
import com.example.ui.theme.TextPrimaryDark
import com.example.ui.theme.TextSecondaryDark
import com.example.ui.theme.TextTertiaryDark

@Composable
fun WatchlistScreen(
    viewModel: MarketViewModel,
    modifier: Modifier = Modifier
) {
    val selectedMarket by viewModel.selectedMarket.collectAsState()
    val marketStatuses by viewModel.marketStatuses.collectAsState()
    val watchlistedStocks by viewModel.watchlistedStocks.collectAsState()
    val selectedStockForDetail by viewModel.selectedStockForDetail.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PulseNavyDeep)
            .testTag("watchlist_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            item(key = "watchlist_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Your Watchlist",
                                color = TextPrimaryDark,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Starred assets monitored with continuous AI signal updates",
                                color = TextSecondaryDark,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    MarketSelector(
                        selectedMarket = selectedMarket,
                        onMarketSelected = { viewModel.selectMarket(it) },
                        marketStatuses = marketStatuses
                    )
                }
            }

            if (watchlistedStocks.isEmpty()) {
                item(key = "empty_watchlist") {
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
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD700).copy(alpha = 0.5f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "No Watchlisted Stocks",
                                color = TextPrimaryDark,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tap the star icon on any ${selectedMarket.label} stock to monitor real-time AI signals and price targets.",
                                color = TextSecondaryDark,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.setTab(AppNavTab.MARKETS) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = PulseNavyDeep)
                            ) {
                                Text(text = "Explore Markets", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                items(
                    items = watchlistedStocks,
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
