package com.example

import com.example.data.MarketRepository
import com.example.model.ChartTimeframe
import com.example.model.Market
import com.example.model.MarketSessionState
import com.example.model.MarketSignal
import com.example.model.MarketStatusCalculator
import com.example.model.StockChartEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ExampleUnitTest {
    @Test
    fun testMarketRepositoryData() {
        val repo = MarketRepository()
        val stocks = repo.stocks.value

        val usStocks = stocks.filter { it.market == Market.US }
        val indiaStocks = stocks.filter { it.market == Market.INDIA }

        assertTrue(usStocks.isNotEmpty())
        assertTrue(indiaStocks.isNotEmpty())

        val buyStocks = stocks.filter { it.signal == MarketSignal.BUY || it.signal == MarketSignal.STRONG_BUY }
        val holdStocks = stocks.filter { it.signal == MarketSignal.HOLD }
        val trimStocks = stocks.filter { it.signal == MarketSignal.TRIM }
        val sellStocks = stocks.filter { it.signal == MarketSignal.SELL }

        assertTrue(buyStocks.isNotEmpty())
        assertTrue(holdStocks.isNotEmpty())
        assertTrue(trimStocks.isNotEmpty())
        assertTrue(sellStocks.isNotEmpty())
    }

    @Test
    fun testWatchlistToggle() {
        val repo = MarketRepository()
        val firstStock = repo.stocks.value.first()
        val originalStatus = firstStock.isWatchlisted

        repo.toggleWatchlist(firstStock.id)
        val updatedStock = repo.stocks.value.first { it.id == firstStock.id }
        assertEquals(!originalStatus, updatedStock.isWatchlisted)
    }

    @Test
    fun testIndiaAndUsMarketHours() {
        // 2026-12-30 12:18 PM PST = 2026-12-31 01:48 AM IST (India CLOSED) & 2026-12-30 15:18 ET (US OPEN)
        val istClosedCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(2026, Calendar.DECEMBER, 31, 1, 48, 0)
        }
        val indiaClosed = MarketStatusCalculator.getStatus(Market.INDIA, istClosedCal.timeInMillis)
        assertEquals(MarketSessionState.CLOSED, indiaClosed.state)
        assertTrue(indiaClosed.badgeText.contains("CLOSED"))

        val usOpen = MarketStatusCalculator.getStatus(Market.US, istClosedCal.timeInMillis)
        assertEquals(MarketSessionState.OPEN, usOpen.state)
        assertTrue(usOpen.badgeText.contains("OPEN"))

        // India open on Wednesday 11:00 AM IST
        val istOpenCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(2026, Calendar.DECEMBER, 30, 11, 0, 0)
        }
        assertEquals(
            MarketSessionState.OPEN,
            MarketStatusCalculator.getStatus(Market.INDIA, istOpenCal.timeInMillis).state
        )

        // India closed on Sunday
        val istSunCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(2026, Calendar.DECEMBER, 27, 11, 0, 0)
        }
        assertEquals(
            MarketSessionState.CLOSED,
            MarketStatusCalculator.getStatus(Market.INDIA, istSunCal.timeInMillis).state
        )

        // US after-hours on Wednesday 5:00 PM ET
        val usAfterCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York")).apply {
            set(2026, Calendar.DECEMBER, 30, 17, 0, 0)
        }
        assertEquals(
            MarketSessionState.AFTER_HOURS,
            MarketStatusCalculator.getStatus(Market.US, usAfterCal.timeInMillis).state
        )
    }

    @Test
    fun testSmaCalculationAndChartTimeframes() {
        val sma = StockChartEngine.calculateSma(listOf(10.0, 20.0, 30.0, 40.0, 50.0), 3)
        assertNull(sma[0])
        assertNull(sma[1])
        assertEquals(20.0, sma[2]!!, 0.001)
        assertEquals(30.0, sma[3]!!, 0.001)
        assertEquals(40.0, sma[4]!!, 0.001)

        val repo = MarketRepository()
        val stock = repo.stocks.value.first { it.symbol == "RELIANCE" }

        ChartTimeframe.entries.forEach { tf ->
            val series = StockChartEngine.generateSeries(stock, tf)
            assertEquals(tf.pointCount, series.points.size)
            assertEquals(stock.price, series.points.last().price, 0.01)
            assertNotNull(series.latestSma20)
            assertNotNull(series.latestSma50)
            assertTrue(series.points.all { it.sma20 != null && it.sma50 != null })
        }
    }
}
