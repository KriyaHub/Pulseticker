package com.example.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class ChartTimeframe(
    val label: String,
    val pointCount: Int,
    val periodTitle: String,
    val smaShortLabel: String = "SMA 20",
    val smaLongLabel: String = "SMA 50"
) {
    D1("1D", 48, "1 Day"),
    W1("1W", 35, "1 Week"),
    M1("1M", 30, "1 Month"),
    M3("3M", 65, "3 Months"),
    Y1("1Y", 90, "1 Year"),
    Y5("5Y", 120, "5 Years")
}

data class ChartPoint(
    val price: Double,
    val label: String,
    val sma20: Double?,
    val sma50: Double?
)

data class StockChartSeries(
    val timeframe: ChartTimeframe,
    val points: List<ChartPoint>,
    val openPrice: Double,
    val currentPrice: Double,
    val periodHigh: Double,
    val periodLow: Double,
    val latestSma20: Double?,
    val latestSma50: Double?
) {
    val priceChange: Double get() = currentPrice - openPrice
    val changePercent: Double get() = if (openPrice == 0.0) 0.0 else (priceChange / openPrice) * 100.0
    val isPositive: Boolean get() = priceChange >= 0.0

    val maCrossoverStatus: String
        get() = when {
            latestSma20 == null || latestSma50 == null -> "Insufficient Data"
            currentPrice >= latestSma20 && latestSma20 >= latestSma50 -> "Bullish • Above SMA 20 & 50"
            currentPrice >= latestSma20 && latestSma20 < latestSma50 -> "Recovering • Above SMA 20"
            currentPrice < latestSma20 && latestSma20 >= latestSma50 -> "Pullback • Testing SMA 50"
            else -> "Bearish • Below SMA 20 & 50"
        }

    val isBullishTrend: Boolean
        get() = (latestSma20 != null && latestSma50 != null && latestSma20 >= latestSma50) || isPositive
}

object StockChartEngine {

    private const val WARMUP_POINTS = 50

    /**
     * Computes exact Simple Moving Average for each index in [prices].
     * Returns null for indices where fewer than [period] samples are available.
     */
    fun calculateSma(prices: List<Double>, period: Int): List<Double?> {
        if (period <= 0 || prices.isEmpty()) return List(prices.size) { null }
        val result = MutableList<Double?>(prices.size) { null }
        var rollingSum = 0.0
        for (i in prices.indices) {
            rollingSum += prices[i]
            if (i >= period) {
                rollingSum -= prices[i - period]
            }
            if (i >= period - 1) {
                result[i] = rollingSum / period
            }
        }
        return result
    }

    /**
     * Builds a deterministic historical price series with SMA 20 and SMA 50 overlays
     * anchored precisely to [stock.price] (and [stock.change] for 1D, [stock.low52]/[stock.high52] for longer ranges).
     */
    fun generateSeries(stock: StockItem, timeframe: ChartTimeframe): StockChartSeries {
        val visibleCount = timeframe.pointCount
        val totalCount = visibleCount + WARMUP_POINTS
        val seed = (stock.symbol.hashCode() * 31) + timeframe.ordinal * 997
        val rng = Random(seed)

        val endPrice = stock.price
        val startPrice = when (timeframe) {
            ChartTimeframe.D1 -> max(0.01, stock.price - stock.change)
            ChartTimeframe.W1 -> endPrice * (1.0 - (if (stock.isPositive) 0.028 else -0.024) + (rng.nextDouble() - 0.5) * 0.025)
            ChartTimeframe.M1 -> endPrice * (1.0 - (if (stock.signal == MarketSignal.STRONG_BUY || stock.signal == MarketSignal.BUY) 0.065 else -0.03) + (rng.nextDouble() - 0.5) * 0.04)
            ChartTimeframe.M3 -> endPrice * (1.0 - (if (stock.isPositive) 0.12 else -0.06) + (rng.nextDouble() - 0.5) * 0.08)
            ChartTimeframe.Y1 -> {
                val rangeMid = (stock.low52 + stock.high52) / 2.0
                val bias = when (stock.signal) {
                    MarketSignal.STRONG_BUY -> stock.low52 * 1.15
                    MarketSignal.BUY -> (stock.low52 + rangeMid) * 0.52
                    MarketSignal.HOLD -> rangeMid
                    MarketSignal.TRIM -> rangeMid * 1.04
                    MarketSignal.SELL -> stock.high52 * 0.88
                    MarketSignal.ALL -> rangeMid
                }
                max(0.01, bias)
            }
            ChartTimeframe.Y5 -> {
                val mult = when (stock.signal) {
                    MarketSignal.STRONG_BUY -> 0.32
                    MarketSignal.BUY -> 0.45
                    MarketSignal.HOLD -> 0.58
                    MarketSignal.TRIM -> 0.52
                    MarketSignal.SELL -> 1.18
                    MarketSignal.ALL -> 0.55
                }
                max(0.01, endPrice * mult)
            }
        }

        val volatility = when (timeframe) {
            ChartTimeframe.D1 -> 0.005
            ChartTimeframe.W1 -> 0.011
            ChartTimeframe.M1 -> 0.018
            ChartTimeframe.M3 -> 0.024
            ChartTimeframe.Y1 -> 0.032
            ChartTimeframe.Y5 -> 0.045
        }

        // Generate warmup + visible prices using a controlled Brownian bridge anchored at startPrice -> endPrice
        val allPrices = DoubleArray(totalCount)
        val rawWalk = DoubleArray(visibleCount)
        rawWalk[0] = 0.0
        val waveFreq = 1.6 + rng.nextDouble() * 2.4
        val wavePhase = rng.nextDouble() * Math.PI * 2.0
        for (i in 1 until visibleCount) {
            val step = (rng.nextDouble() - 0.5) * 2.0 * volatility
            val cyclical = sin((i.toDouble() / visibleCount) * Math.PI * waveFreq + wavePhase) * volatility * 0.35
            rawWalk[i] = rawWalk[i - 1] + step + cyclical
        }
        val walkEnd = rawWalk[visibleCount - 1]

        // Fill visible prices bridged cleanly from startPrice to endPrice
        val minBound = if (timeframe == ChartTimeframe.Y1) min(stock.low52, startPrice) * 0.96 else min(startPrice, endPrice) * 0.55
        val maxBound = if (timeframe == ChartTimeframe.Y1) max(stock.high52, endPrice) * 1.04 else max(startPrice, endPrice) * 1.55

        for (i in 0 until visibleCount) {
            val t = i.toDouble() / (visibleCount - 1).coerceAtLeast(1)
            val linear = startPrice + (endPrice - startPrice) * t
            val bridgeOffset = (rawWalk[i] - t * walkEnd) * linear
            val clamped = (linear + bridgeOffset).coerceIn(max(0.01, minBound), maxBound)
            allPrices[WARMUP_POINTS + i] = clamped
        }
        // Guarantee exact endpoints
        allPrices[WARMUP_POINTS] = startPrice
        allPrices[totalCount - 1] = endPrice

        // Backward-generate warmup points prior to visible start so SMA20/SMA50 are populated across full window
        var backCursor = startPrice
        for (i in WARMUP_POINTS - 1 downTo 0) {
            val drift = when (stock.signal) {
                MarketSignal.STRONG_BUY, MarketSignal.BUY -> -0.0025
                MarketSignal.SELL, MarketSignal.TRIM -> 0.0020
                else -> 0.0
            }
            backCursor = max(0.01, backCursor * (1.0 + drift + (rng.nextDouble() - 0.5) * volatility * 0.9))
            allPrices[i] = backCursor
        }

        val priceList = allPrices.toList()
        val sma20List = calculateSma(priceList, 20)
        val sma50List = calculateSma(priceList, 50)
        val labels = buildLabels(stock.market, timeframe, visibleCount)

        val visiblePoints = (0 until visibleCount).map { idx ->
            val absIdx = WARMUP_POINTS + idx
            ChartPoint(
                price = allPrices[absIdx],
                label = labels[idx],
                sma20 = sma20List[absIdx],
                sma50 = sma50List[absIdx]
            )
        }

        val high = visiblePoints.maxOf { it.price }
        val low = visiblePoints.minOf { it.price }
        val lastPt = visiblePoints.last()

        return StockChartSeries(
            timeframe = timeframe,
            points = visiblePoints,
            openPrice = startPrice,
            currentPrice = endPrice,
            periodHigh = high,
            periodLow = low,
            latestSma20 = lastPt.sma20,
            latestSma50 = lastPt.sma50
        )
    }

    private fun buildLabels(market: Market, timeframe: ChartTimeframe, count: Int): List<String> {
        val cal = Calendar.getInstance()
        return when (timeframe) {
            ChartTimeframe.D1 -> {
                val startMinutes = if (market == Market.INDIA) 9 * 60 + 15 else 9 * 60 + 30
                val totalMinutes = if (market == Market.INDIA) 375 else 390
                (0 until count).map { i ->
                    val m = startMinutes + ((totalMinutes * i) / (count - 1).coerceAtLeast(1))
                    val h24 = m / 60
                    val min = m % 60
                    val amPm = if (h24 < 12) "AM" else "PM"
                    val h12 = when {
                        h24 == 0 -> 12
                        h24 > 12 -> h24 - 12
                        else -> h24
                    }
                    String.format(Locale.US, "%d:%02d %s", h12, min, amPm)
                }
            }
            ChartTimeframe.W1 -> {
                val fmt = SimpleDateFormat("EEE ha", Locale.US)
                (count - 1 downTo 0).map { offset ->
                    val c = cal.clone() as Calendar
                    c.add(Calendar.HOUR_OF_DAY, -offset * 4)
                    fmt.format(c.time)
                }
            }
            ChartTimeframe.M1 -> {
                val fmt = SimpleDateFormat("MMM d", Locale.US)
                (count - 1 downTo 0).map { offset ->
                    val c = cal.clone() as Calendar
                    c.add(Calendar.DAY_OF_YEAR, -offset)
                    fmt.format(c.time)
                }
            }
            ChartTimeframe.M3 -> {
                val fmt = SimpleDateFormat("MMM d", Locale.US)
                (count - 1 downTo 0).map { offset ->
                    val c = cal.clone() as Calendar
                    c.add(Calendar.DAY_OF_YEAR, -((offset * 90) / (count - 1).coerceAtLeast(1)))
                    fmt.format(c.time)
                }
            }
            ChartTimeframe.Y1 -> {
                val fmt = SimpleDateFormat("MMM yy", Locale.US)
                (count - 1 downTo 0).map { offset ->
                    val c = cal.clone() as Calendar
                    c.add(Calendar.DAY_OF_YEAR, -((offset * 365) / (count - 1).coerceAtLeast(1)))
                    fmt.format(c.time)
                }
            }
            ChartTimeframe.Y5 -> {
                val fmt = SimpleDateFormat("MMM ''yy", Locale.US)
                (count - 1 downTo 0).map { offset ->
                    val c = cal.clone() as Calendar
                    c.add(Calendar.DAY_OF_YEAR, -((offset * 1825) / (count - 1).coerceAtLeast(1)))
                    fmt.format(c.time)
                }
            }
        }
    }
}
