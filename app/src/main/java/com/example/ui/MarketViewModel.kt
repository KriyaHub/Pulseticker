package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MarketRepository
import com.example.model.AiMessage
import com.example.model.Market
import com.example.model.MarketAlert
import com.example.model.MarketIndex
import com.example.model.MarketSegment
import com.example.model.MarketSignal
import com.example.model.MarketStatus
import com.example.model.MarketStatusCalculator
import com.example.model.MessageSender
import com.example.model.StockItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppNavTab(val label: String, val icon: String) {
    MARKETS("Markets", "candlestick_chart"),
    AI_ASK("AI Ask", "auto_awesome"),
    WATCHLIST("Watchlist", "star"),
    ALERTS("Alerts", "notifications")
}

data class SignalCounts(
    val all: Int = 0,
    val strongBuy: Int = 0,
    val buy: Int = 0,
    val hold: Int = 0,
    val trim: Int = 0,
    val sell: Int = 0
)

class MarketViewModel(
    private val repository: MarketRepository = MarketRepository()
) : ViewModel() {

    private val _currentTab = MutableStateFlow(AppNavTab.MARKETS)
    val currentTab: StateFlow<AppNavTab> = _currentTab.asStateFlow()

    private val _selectedMarket = MutableStateFlow(Market.US)
    val selectedMarket: StateFlow<Market> = _selectedMarket.asStateFlow()

    private val _selectedSegment = MutableStateFlow(MarketSegment.ALL)
    val selectedSegment: StateFlow<MarketSegment> = _selectedSegment.asStateFlow()

    private val _selectedSignal = MutableStateFlow(MarketSignal.ALL)
    val selectedSignal: StateFlow<MarketSignal> = _selectedSignal.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStockForDetail = MutableStateFlow<StockItem?>(null)
    val selectedStockForDetail: StateFlow<StockItem?> = _selectedStockForDetail.asStateFlow()

    // AI Ask Conversation State
    private val initialAiMessages = listOf(
        AiMessage(
            id = "m1",
            sender = MessageSender.AI,
            text = "Hello! I am Market Pulse AI, your personal sharemarket copilot for US & Indian equities. Ask me about Buy/Hold/Trim signals, sector rotations, earnings catalysts, or company comparisons.",
            timestamp = "Just now",
            suggestedStocks = repository.stocks.value.filter { it.signal == MarketSignal.STRONG_BUY }.take(3)
        )
    )
    private val _aiChatMessages = MutableStateFlow(initialAiMessages)
    val aiChatMessages: StateFlow<List<AiMessage>> = _aiChatMessages.asStateFlow()

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _clockMillis = MutableStateFlow(System.currentTimeMillis())

    init {
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                _clockMillis.value = System.currentTimeMillis()
            }
        }
    }

    val marketStatuses: StateFlow<Map<Market, MarketStatus>> = combine(
        _clockMillis,
        _selectedMarket
    ) { now, _ ->
        Market.entries.associateWith { market ->
            MarketStatusCalculator.getStatus(market, now)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        Market.entries.associateWith { MarketStatusCalculator.getStatus(it) }
    )

    val selectedMarketStatus: StateFlow<MarketStatus> = combine(
        marketStatuses,
        _selectedMarket
    ) { map, market ->
        map[market] ?: MarketStatusCalculator.getStatus(market)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        MarketStatusCalculator.getStatus(Market.US)
    )

    val indices: StateFlow<List<MarketIndex>> = combine(
        repository.indices,
        _selectedMarket
    ) { list, market ->
        list.filter { it.market == market }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alerts: StateFlow<List<MarketAlert>> = repository.alerts

    val allStocks: StateFlow<List<StockItem>> = repository.stocks

    val filteredStocks: StateFlow<List<StockItem>> = combine(
        repository.stocks,
        _selectedMarket,
        _selectedSegment,
        _selectedSignal,
        _searchQuery
    ) { stocks, market, segment, signal, query ->
        stocks.filter { stock ->
            val matchMarket = stock.market == market
            val matchSegment = segment == MarketSegment.ALL || stock.segment == segment
            val matchSignal = when (signal) {
                MarketSignal.ALL -> true
                MarketSignal.STRONG_BUY -> stock.signal == MarketSignal.STRONG_BUY
                MarketSignal.BUY -> stock.signal == MarketSignal.BUY || stock.signal == MarketSignal.STRONG_BUY
                MarketSignal.HOLD -> stock.signal == MarketSignal.HOLD
                MarketSignal.TRIM -> stock.signal == MarketSignal.TRIM
                MarketSignal.SELL -> stock.signal == MarketSignal.SELL
            }
            val matchQuery = if (query.isBlank()) true else {
                stock.symbol.contains(query, ignoreCase = true) ||
                        stock.name.contains(query, ignoreCase = true) ||
                        stock.exchange.contains(query, ignoreCase = true)
            }
            matchMarket && matchSegment && matchSignal && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchlistedStocks: StateFlow<List<StockItem>> = repository.stocks.combine(_selectedMarket) { stocks, market ->
        stocks.filter { it.isWatchlisted && it.market == market }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val signalCounts: StateFlow<SignalCounts> = combine(
        repository.stocks,
        _selectedMarket,
        _selectedSegment
    ) { stocks, market, segment ->
        val scoped = stocks.filter { stock ->
            stock.market == market && (segment == MarketSegment.ALL || stock.segment == segment)
        }
        SignalCounts(
            all = scoped.size,
            strongBuy = scoped.count { it.signal == MarketSignal.STRONG_BUY },
            buy = scoped.count { it.signal == MarketSignal.BUY || it.signal == MarketSignal.STRONG_BUY },
            hold = scoped.count { it.signal == MarketSignal.HOLD },
            trim = scoped.count { it.signal == MarketSignal.TRIM },
            sell = scoped.count { it.signal == MarketSignal.SELL }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SignalCounts())

    fun setTab(tab: AppNavTab) {
        _currentTab.value = tab
    }

    fun selectMarket(market: Market) {
        _selectedMarket.value = market
    }

    fun selectSegment(segment: MarketSegment) {
        _selectedSegment.value = segment
    }

    fun selectSignal(signal: MarketSignal) {
        _selectedSignal.value = signal
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openStockDetail(stock: StockItem) {
        _selectedStockForDetail.value = stock
    }

    fun closeStockDetail() {
        _selectedStockForDetail.value = null
    }

    fun toggleWatchlist(stockId: String) {
        repository.toggleWatchlist(stockId)
        _selectedStockForDetail.value?.let { current ->
            if (current.id == stockId) {
                _selectedStockForDetail.value = current.copy(isWatchlisted = !current.isWatchlisted)
            }
        }
    }

    fun toggleAlert(stockId: String) {
        repository.toggleAlert(stockId)
        _selectedStockForDetail.value?.let { current ->
            if (current.id == stockId) {
                _selectedStockForDetail.value = current.copy(hasAlert = !current.hasAlert)
            }
        }
    }

    fun createPriceAlert(stock: StockItem, targetPrice: String) {
        repository.addAlert(
            symbol = stock.symbol,
            name = stock.name,
            market = stock.market,
            alertType = "Price Trigger Alert",
            targetValue = "${stock.currency}$targetPrice"
        )
        repository.toggleAlert(stock.id)
    }

    fun askAboutStock(stock: StockItem) {
        closeStockDetail()
        setTab(AppNavTab.AI_ASK)
        askAi("What is the AI analysis and signal guidance on ${stock.symbol} (${stock.name})?")
    }

    fun askAi(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank()) return

        val userMsg = AiMessage(
            id = "user_${System.currentTimeMillis()}",
            sender = MessageSender.USER,
            text = trimmed,
            timestamp = "Just now"
        )
        _aiChatMessages.value = _aiChatMessages.value + userMsg
        _isAiThinking.value = true

        viewModelScope.launch {
            delay(600) // Brief realistic analysis latency

            val stocks = repository.stocks.value
            val lower = trimmed.lowercase()

            // Find matching stocks mentioned
            val matchedStocks = stocks.filter { stock ->
                lower.contains(stock.symbol.lowercase()) ||
                        lower.contains(stock.name.lowercase().take(5))
            }

            val responseText = when {
                matchedStocks.isNotEmpty() -> {
                    val s = matchedStocks.first()
                    val signalReason = when (s.signal) {
                        MarketSignal.STRONG_BUY -> "is rated STRONG BUY (${s.signalConfidence}% confidence) due to superior earnings momentum and expanding operational margins."
                        MarketSignal.BUY -> "carries a BUY recommendation with solid risk-reward upside toward ${s.currency}${String.format("%,.1f", s.targetPrice)}."
                        MarketSignal.HOLD -> "is recommended as a HOLD. While underlying fundamentals remain stable, technical indicators advise holding existing allocation."
                        MarketSignal.TRIM -> "triggers a TRIM signal (${s.signalConfidence}% confidence). Elevated multiple expansion and resistance zones warrant locking in gains."
                        MarketSignal.SELL -> "carries a SELL signal. Severe cash-flow contraction and margin compression suggest rotating capital into higher-conviction assets."
                        MarketSignal.ALL -> "is actively monitored."
                    }
                    "${s.symbol} (${s.name}) currently trades at ${s.formattedPrice} (${s.formattedChange}).\n\nAI Signal: ${s.signal.label.uppercase()} ($signalReason)\n\nKey Catalysts:\n" +
                            s.catalysts.joinToString("\n") { "• $it" } +
                            "\n\nFundamental metrics: P/E ${if (s.peRatio > 0) s.peRatio else "N/A"}, Market Cap ${s.marketCap}, RSI ${s.rsi}/100."
                }
                lower.contains("strong buy") || lower.contains("top buy") || lower.contains("best buy") -> {
                    val topBuys = stocks.filter { it.signal == MarketSignal.STRONG_BUY }
                    "Here are the top Strong Buy opportunities across US & Indian markets based on proprietary AI momentum models:\n\n" +
                            topBuys.joinToString("\n") {
                                "• ${it.market.flag} ${it.symbol} (${it.segment.label}): ${it.formattedPrice} | Target: ${it.currency}${String.format("%,.0f", it.targetPrice)} (+${String.format("%.1f", ((it.targetPrice - it.price)/it.price)*100)}%)"
                            } + "\n\nAll names feature >90% AI confidence ratings with positive earnings revisions."
                }
                lower.contains("trim") || lower.contains("sell") -> {
                    val trims = stocks.filter { it.signal == MarketSignal.TRIM || it.signal == MarketSignal.SELL }
                    "Active Trim & Sell signals detected in current portfolio coverage:\n\n" +
                            trims.joinToString("\n") {
                                "• ${it.market.flag} ${it.symbol} [${it.signal.label}]: ${it.formattedPrice} | Key reason: ${it.aiSummary.take(90)}..."
                            } + "\n\nRecommendation: Reduce exposure into technical rallies to preserve capital."
                }
                lower.contains("india") || lower.contains("nifty") || lower.contains("sensex") -> {
                    val indiaStocks = stocks.filter { it.market == Market.INDIA }
                    "Indian Market Overview (NIFTY 50 / SENSEX):\n\n" +
                            "Macro sentiment remains resilient with domestic institutional inflows sustaining premium valuations. Key sector highlights:\n" +
                            "• Banking & Fin: HDFC Bank offers attractive risk-reward on normalized credit-deposit metrics.\n" +
                            "• Consumer & Quick Commerce: Zomato (Blinkit) experiencing strong top-line operating leverage.\n" +
                            "• Conglomerate Energy: Reliance Industries supported by telecom tariff hikes."
                }
                lower.contains("us") || lower.contains("nasdaq") || lower.contains("s&p") -> {
                    "US Market Overview (S&P 500 / NASDAQ 100):\n\n" +
                            "AI infrastructure spending by major hyperscalers continues to drive mega-cap semiconductor outperformance (NVDA, MSFT, AAPL, AMZN).\n" +
                            "• Semiconductor Leader: NVIDIA Blackwell accelerator production ramp remains the key market catalyst.\n" +
                            "• Healthcare Innovation: Eli Lilly benefiting from explosive GLP-1 adoption."
                }
                lower.contains("tech") || lower.contains("ai") -> {
                    val techStocks = stocks.filter { it.segment == MarketSegment.TECH }
                    "Technology & AI Sector Analysis:\n\n" +
                            techStocks.joinToString("\n") {
                                "• ${it.symbol} (${it.market.label}): Signal ${it.signal.label} | ${it.formattedPrice}"
                            } + "\n\nAI hardware continues to lead software recovery in both US and Indian markets."
                }
                else -> {
                    "Analysis for: '$trimmed'\n\nMarket breadth indicates constructive rotation into Large Cap and AI infrastructure leaders across US and Indian indices. We recommend focusing accumulation on Strong Buy assets while setting strict trailing stop-losses on Trim candidates."
                }
            }

            val aiMsg = AiMessage(
                id = "ai_${System.currentTimeMillis()}",
                sender = MessageSender.AI,
                text = responseText,
                timestamp = "Just now",
                suggestedStocks = if (matchedStocks.isNotEmpty()) matchedStocks else stocks.filter { it.signal == MarketSignal.STRONG_BUY }.take(2)
            )

            _aiChatMessages.value = _aiChatMessages.value + aiMsg
            _isAiThinking.value = false
        }
    }
}
