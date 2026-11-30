package com.github.kfinance.yahoo

import com.github.kfinance.yahoo.model.Chart
import com.github.kfinance.yahoo.service.ChartService
import java.io.IOException

class YahooFinanceAPI @JvmOverloads constructor(private val chartService: ChartService = ChartService()) {
    @JvmOverloads
    @Throws(IOException::class, InterruptedException::class)
    fun getChartByPeriod(
        symbol: String,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): Result<Chart> =
        chartService.getChartByPeriod(symbol, interval, period1, period2, timezone)

    @JvmOverloads
    @Throws(IOException::class, InterruptedException::class)
    fun getChartsByPeriod(
        symbols: List<String>,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): Result<List<Chart>> =
        chartService.getChartsByPeriod(symbols, interval, period1, period2, timezone)

    @JvmOverloads
    @Throws(IOException::class, InterruptedException::class)
    fun getChartByRange(symbol: String, interval: String?, range: String?, timezone: String? = null): Result<Chart> =
        chartService.getChartByRange(symbol, interval, range, timezone)

    @JvmOverloads
    @Throws(IOException::class, InterruptedException::class)
    fun getChartsByRange(
        symbols: List<String>,
        interval: String?,
        range: String?,
        timezone: String? = null
    ): Result<List<Chart>> =
        chartService.getChartsByRange(symbols, interval, range, timezone)
}
