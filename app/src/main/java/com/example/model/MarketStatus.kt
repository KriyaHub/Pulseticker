package com.example.model

import java.util.Calendar
import java.util.TimeZone

enum class MarketSessionState {
    OPEN,
    PRE_MARKET,
    AFTER_HOURS,
    CLOSED
}

data class MarketStatus(
    val market: Market,
    val state: MarketSessionState,
    val badgeText: String,
    val detailText: String,
    val localTimeText: String,
    val timezoneLabel: String
) {
    val isOpen: Boolean get() = state == MarketSessionState.OPEN
    val isExtended: Boolean get() = state == MarketSessionState.PRE_MARKET || state == MarketSessionState.AFTER_HOURS
}

object MarketStatusCalculator {

    private val indiaTz: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")
    private val usTz: TimeZone = TimeZone.getTimeZone("America/New_York")

    fun getStatus(market: Market, nowMillis: Long = System.currentTimeMillis()): MarketStatus {
        return when (market) {
            Market.INDIA -> computeIndiaStatus(nowMillis)
            Market.US -> computeUsStatus(nowMillis)
        }
    }

    private fun computeIndiaStatus(nowMillis: Long): MarketStatus {
        val cal = Calendar.getInstance(indiaTz).apply { timeInMillis = nowMillis }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val minutesOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val localTime = formatTime12h(cal)

        val isWeekend = dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
        val openMin = 9 * 60 + 15       // 09:15 IST
        val preOpenMin = 9 * 60         // 09:00 IST
        val closeMin = 15 * 60 + 30     // 15:30 IST

        val nextTradingDay = when (dayOfWeek) {
            Calendar.FRIDAY -> "Mon"
            Calendar.SATURDAY -> "Mon"
            Calendar.SUNDAY -> "Mon"
            else -> "tomorrow"
        }

        val (state, badge, detail) = when {
            isWeekend -> Triple(
                MarketSessionState.CLOSED,
                "MARKET CLOSED",
                "Opens Mon 9:15 AM IST"
            )
            minutesOfDay in openMin until closeMin -> Triple(
                MarketSessionState.OPEN,
                "LIVE • OPEN",
                "Closes 3:30 PM IST"
            )
            minutesOfDay in preOpenMin until openMin -> Triple(
                MarketSessionState.PRE_MARKET,
                "PRE-OPEN",
                "Opens 9:15 AM IST"
            )
            minutesOfDay < preOpenMin -> Triple(
                MarketSessionState.CLOSED,
                "MARKET CLOSED",
                "Opens today 9:15 AM IST"
            )
            else -> Triple(
                MarketSessionState.CLOSED,
                "MARKET CLOSED",
                "Opens $nextTradingDay 9:15 AM IST"
            )
        }

        return MarketStatus(
            market = Market.INDIA,
            state = state,
            badgeText = badge,
            detailText = detail,
            localTimeText = "$localTime IST",
            timezoneLabel = "IST"
        )
    }

    private fun computeUsStatus(nowMillis: Long): MarketStatus {
        val cal = Calendar.getInstance(usTz).apply { timeInMillis = nowMillis }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val minutesOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val localTime = formatTime12h(cal)

        val isWeekend = dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
        val preOpenMin = 4 * 60         // 04:00 ET
        val openMin = 9 * 60 + 30       // 09:30 ET
        val closeMin = 16 * 60          // 16:00 ET
        val afterCloseMin = 20 * 60     // 20:00 ET

        val nextTradingDay = when (dayOfWeek) {
            Calendar.FRIDAY -> "Mon"
            Calendar.SATURDAY -> "Mon"
            Calendar.SUNDAY -> "Mon"
            else -> "tomorrow"
        }

        val (state, badge, detail) = when {
            isWeekend -> Triple(
                MarketSessionState.CLOSED,
                "MARKET CLOSED",
                "Opens Mon 9:30 AM ET"
            )
            minutesOfDay in openMin until closeMin -> Triple(
                MarketSessionState.OPEN,
                "LIVE • OPEN",
                "Closes 4:00 PM ET"
            )
            minutesOfDay in preOpenMin until openMin -> Triple(
                MarketSessionState.PRE_MARKET,
                "PRE-MARKET",
                "Opens 9:30 AM ET"
            )
            minutesOfDay in closeMin until afterCloseMin -> Triple(
                MarketSessionState.AFTER_HOURS,
                "AFTER-HOURS",
                "Regular closed • Opens $nextTradingDay 9:30 AM ET"
            )
            minutesOfDay < preOpenMin -> Triple(
                MarketSessionState.CLOSED,
                "MARKET CLOSED",
                "Opens today 9:30 AM ET"
            )
            else -> Triple(
                MarketSessionState.CLOSED,
                "MARKET CLOSED",
                "Opens $nextTradingDay 9:30 AM ET"
            )
        }

        return MarketStatus(
            market = Market.US,
            state = state,
            badgeText = badge,
            detailText = detail,
            localTimeText = "$localTime ET",
            timezoneLabel = "ET"
        )
    }

    private fun formatTime12h(cal: Calendar): String {
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format("%d:%02d %s", hour12, minute, amPm)
    }
}
