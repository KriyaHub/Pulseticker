package com.example.model

enum class Market(val label: String, val flag: String, val currencySymbol: String, val exchanges: String) {
    US("US Markets", "🇺🇸", "$", "NASDAQ • NYSE"),
    INDIA("Indian Markets", "🇮🇳", "₹", "NSE • BSE")
}

enum class MarketSegment(val label: String, val iconName: String) {
    ALL("All Sectors", "apps"),
    TECH("Tech & AI", "memory"),
    FINANCE("Banking & Fin", "account_balance"),
    ENERGY("Energy & Oil", "bolt"),
    HEALTHCARE("Pharma & Health", "medical_services"),
    AUTO_EV("Auto & EV", "directions_car"),
    CONSUMER("Consumer & FMCG", "shopping_cart"),
    LARGE_CAP("Large Cap", "trending_up")
}

enum class MarketSignal(
    val label: String,
    val description: String
) {
    ALL("All Signals", "Showing all ratings"),
    STRONG_BUY("Strong Buy", "High conviction accumulation zone"),
    BUY("Buy", "Favorable risk-to-reward upside"),
    HOLD("Hold", "Maintain current position with stop-loss"),
    TRIM("Trim", "Book partial profits / reduce risk exposure"),
    SELL("Sell", "Exit rally into resistance")
}

data class StockItem(
    val id: String,
    val symbol: String,
    val name: String,
    val exchange: String,
    val market: Market,
    val segment: MarketSegment,
    val price: Double,
    val change: Double,
    val changePercent: Double,
    val currency: String,
    val signal: MarketSignal,
    val signalConfidence: Int,
    val targetPrice: Double,
    val high52: Double,
    val low52: Double,
    val peRatio: Double,
    val marketCap: String,
    val volume: String,
    val sparkline: List<Float>,
    val aiSummary: String,
    val catalysts: List<String>,
    val rsi: Int = 54,
    val isWatchlisted: Boolean = false,
    val hasAlert: Boolean = false
) {
    val isPositive: Boolean get() = change >= 0
    val formattedPrice: String get() = "$currency${String.format("%,.2f", price)}"
    val formattedChange: String get() {
        val sign = if (change >= 0) "+" else ""
        return "$sign${String.format("%,.2f", change)} ($sign${String.format("%.2f", changePercent)}%)"
    }
}

data class MarketIndex(
    val id: String,
    val name: String,
    val market: Market,
    val value: String,
    val change: String,
    val isPositive: Boolean
)

data class MarketAlert(
    val id: String,
    val symbol: String,
    val name: String,
    val market: Market,
    val alertType: String,
    val targetValue: String,
    val timestamp: String,
    val isTriggered: Boolean = false
)

enum class MessageSender {
    USER, AI
}

data class AiMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val timestamp: String,
    val suggestedStocks: List<StockItem> = emptyList()
)
