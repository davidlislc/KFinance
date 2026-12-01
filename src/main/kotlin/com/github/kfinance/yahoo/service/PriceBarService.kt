package com.github.kfinance.yahoo.service

import com.github.kfinance.yahoo.model.PriceBar
import com.github.kfinance.yahoo.model.toPriceBars

class PriceBarService @JvmOverloads constructor(
    private val chartService: ChartService = ChartService()
) {
    @JvmOverloads
    fun getChartByRange(
        symbol: String,
        interval: String?,
        range: String?,
        timezone: String? = null
    ): Result<List<PriceBar>> =
        chartService.getChartByRange(symbol, interval, range, timezone)
            .mapCatching { it.toPriceBars() }

    @JvmOverloads
    fun getChartsByRange(
        symbols: List<String>,
        interval: String?,
        range: String?,
        timezone: String? = null
    ): Result<List<List<PriceBar>>> =
        chartService.getChartsByRange(symbols, interval, range, timezone)
            .mapCatching { charts -> charts.map { it.toPriceBars() } }

    @JvmOverloads
    fun getChartByPeriod(
        symbol: String,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): Result<List<PriceBar>> =
        chartService.getChartByPeriod(symbol, interval, period1, period2, timezone)
            .mapCatching { it.toPriceBars() }

    @JvmOverloads
    fun getChartsByPeriod(
        symbols: List<String>,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): Result<List<List<PriceBar>>> =
        chartService.getChartsByPeriod(symbols, interval, period1, period2, timezone)
            .mapCatching { charts -> charts.map { it.toPriceBars() } }
}