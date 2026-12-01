package com.github.kfinance.yahoo.model

data class PriceBar(
    val timestamp: String,
    val low: Double?,
    val high: Double?,
    val open: Double?,
    val close: Double?
)

fun Chart.toPriceBars(): List<PriceBar> {
    val timestamps = requireNotNull(timestamp) { "Chart timestamps are missing" }
    val quote = requireNotNull(indicators?.quote?.singleOrNull()) {
        "Chart must contain exactly one quote"
    }
    val lows = requireNotNull(quote.low) { "Low prices are missing" }
    val highs = requireNotNull(quote.high) { "High prices are missing" }
    val opens = requireNotNull(quote.open) { "Open prices are missing" }
    val closes = requireNotNull(quote.close) { "Close prices are missing" }

    require(listOf(lows, highs, opens, closes).all { it.size == timestamps.size }) {
        "Price arrays must match the number of timestamps"
    }

    return timestamps.indices.map { i ->
        PriceBar(timestamps[i], lows[i], highs[i], opens[i], closes[i])
    }
}