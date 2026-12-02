package com.github.davidlislc.kfinance.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.logging.Logger

class Chart {
    private val logger = Logger.getLogger(Chart::class.java.name)

    var symbol: String? = null
    var currency: String? = null
    var exchangeTimezoneName: String? = null
    var timestamp: List<String>? = null
    var indicators: Indicators? = null

    override fun toString() =
        "Chart{symbol='$symbol', currency='$currency', exchangeTimezoneName='$exchangeTimezoneName', timestamp=$timestamp, indicators=$indicators}"

    fun toPriceBars(): List<PriceBar> {
        logger.fine("Entering toPriceBars")
        val dates = timestamp
        val ticker = symbol
        val quote = indicators?.quote?.firstOrNull()
        if (dates == null || ticker == null || quote == null) {
            logger.warning("Leaving toPriceBars: missing timestamp, symbol, or quote data")
            return emptyList()
        }
        val bars = dates.indices.mapNotNull { i ->
            val open = quote.open?.getOrNull(i)
            val high = quote.high?.getOrNull(i)
            val low = quote.low?.getOrNull(i)
            val close = quote.close?.getOrNull(i)
            val volume = quote.volume?.getOrNull(i)
            if (open == null && high == null && low == null && close == null) null
            else PriceBar(
                ticker = ticker,
                tradeTime = if (dates[i].length == 10) {
                    LocalDate.parse(dates[i]).atStartOfDay()
                } else {
                    LocalDateTime.parse(dates[i], DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                },
                open = open, high = high, low = low, close = close, volume = volume
            )
        }
        logger.fine("Leaving toPriceBars: count=${bars.size}")
        return bars
    }

}
