package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppNavTab
import com.example.ui.MarketViewModel
import com.example.ui.screens.AiAskScreen
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.MarketsScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.PulseCyan
import com.example.ui.theme.PulseNavyCard
import com.example.ui.theme.PulseNavyDeep
import com.example.ui.theme.PulseTeal
import com.example.ui.theme.PulseTickerTheme
import com.example.ui.theme.TextTertiaryDark

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PulseTickerTheme {
                PulseTickerApp()
            }
        }
    }
}

@Composable
fun PulseTickerApp(viewModel: MarketViewModel = viewModel()) {
    val currentTab by viewModel.currentTab.collectAsState()

    // Handle back button when navigating secondary tabs to return to Markets
    BackHandler(enabled = currentTab != AppNavTab.MARKETS) {
        viewModel.setTab(AppNavTab.MARKETS)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(PulseNavyDeep),
        containerColor = PulseNavyDeep,
        bottomBar = {
            NavigationBar(
                containerColor = PulseNavyCard,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("main_bottom_nav")
            ) {
                // Tab 1: Markets
                NavigationBarItem(
                    selected = currentTab == AppNavTab.MARKETS,
                    onClick = { viewModel.setTab(AppNavTab.MARKETS) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppNavTab.MARKETS) Icons.Filled.ShowChart else Icons.Outlined.ShowChart,
                            contentDescription = "Markets",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Markets",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == AppNavTab.MARKETS) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PulseCyan,
                        selectedTextColor = PulseCyan,
                        unselectedIconColor = TextTertiaryDark,
                        unselectedTextColor = TextTertiaryDark,
                        indicatorColor = PulseCyan.copy(alpha = 0.18f)
                    ),
                    modifier = Modifier.testTag("nav_item_markets")
                )

                // Tab 2: AI Ask Copilot
                NavigationBarItem(
                    selected = currentTab == AppNavTab.AI_ASK,
                    onClick = { viewModel.setTab(AppNavTab.AI_ASK) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppNavTab.AI_ASK) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                            contentDescription = "AI Ask",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "AI Ask",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == AppNavTab.AI_ASK) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PulseTeal,
                        selectedTextColor = PulseTeal,
                        unselectedIconColor = TextTertiaryDark,
                        unselectedTextColor = TextTertiaryDark,
                        indicatorColor = PulseTeal.copy(alpha = 0.18f)
                    ),
                    modifier = Modifier.testTag("nav_item_ai_ask")
                )

                // Tab 3: Watchlist
                NavigationBarItem(
                    selected = currentTab == AppNavTab.WATCHLIST,
                    onClick = { viewModel.setTab(AppNavTab.WATCHLIST) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppNavTab.WATCHLIST) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Watchlist",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Watchlist",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == AppNavTab.WATCHLIST) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFFD700),
                        selectedTextColor = Color(0xFFFFD700),
                        unselectedIconColor = TextTertiaryDark,
                        unselectedTextColor = TextTertiaryDark,
                        indicatorColor = Color(0xFFFFD700).copy(alpha = 0.18f)
                    ),
                    modifier = Modifier.testTag("nav_item_watchlist")
                )

                // Tab 4: Alerts
                NavigationBarItem(
                    selected = currentTab == AppNavTab.ALERTS,
                    onClick = { viewModel.setTab(AppNavTab.ALERTS) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppNavTab.ALERTS) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                            contentDescription = "Alerts",
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Alerts",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == AppNavTab.ALERTS) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PulseCyan,
                        selectedTextColor = PulseCyan,
                        unselectedIconColor = TextTertiaryDark,
                        unselectedTextColor = TextTertiaryDark,
                        indicatorColor = PulseCyan.copy(alpha = 0.18f)
                    ),
                    modifier = Modifier.testTag("nav_item_alerts")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                AppNavTab.MARKETS -> MarketsScreen(viewModel = viewModel)
                AppNavTab.AI_ASK -> AiAskScreen(viewModel = viewModel)
                AppNavTab.WATCHLIST -> WatchlistScreen(viewModel = viewModel)
                AppNavTab.ALERTS -> AlertsScreen(viewModel = viewModel)
            }
        }
    }
}
