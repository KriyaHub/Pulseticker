package com.example

import com.example.data.MarketRepository
import com.example.model.Market
import com.example.model.MarketSegment
import com.example.model.MarketSignal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testMarketRepositoryData() {
        val repo = MarketRepository()
        val stocks = repo.stocks.value

        // Verify US and Indian stocks are populated
        val usStocks = stocks.filter { it.market == Market.US }
        val indiaStocks = stocks.filter { it.market == Market.INDIA }

        assertTrue(usStocks.isNotEmpty())
        assertTrue(indiaStocks.isNotEmpty())

        // Verify signals exist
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
}
