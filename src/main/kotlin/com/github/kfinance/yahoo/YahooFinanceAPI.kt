package com.github.kfinance.yahoo

import com.github.kfinance.yahoo.model.Chart
import com.github.kfinance.yahoo.service.ChartService
import com.github.kfinance.yahoo.util.TableBuilder
import java.io.IOException

class YahooFinanceAPI @JvmOverloads constructor(private val chartService: com.github.kfinance.yahoo.service.ChartService = _root_ide_package_.com.github.kfinance.yahoo.service.ChartService()) {
    @JvmOverloads
    @Throws(IOException::class, InterruptedException::class)
    fun getChartByPeriod(
        symbol: String,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): com.github.kfinance.yahoo.model.Chart =
        chartService.getChartByPeriod(symbol, interval, period1, period2, timezone)

    @JvmOverloads
    @Throws(IOException::class, InterruptedException::class)
    fun getChartsByPeriod(
        symbols: List<String>,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): List<com.github.kfinance.yahoo.model.Chart> =
        chartService.getChartsByPeriod(symbols, interval, period1, period2, timezone)

    @JvmOverloads
    @Throws(IOException::class, InterruptedException::class)
    fun getChartByRange(symbol: String, interval: String?, range: String?, timezone: String? = null): com.github.kfinance.yahoo.model.Chart =
        chartService.getChartByRange(symbol, interval, range, timezone)

    @JvmOverloads
    @Throws(IOException::class, InterruptedException::class)
    fun getChartsByRange(
        symbols: List<String>,
        interval: String?,
        range: String?,
        timezone: String? = null
    ): List<com.github.kfinance.yahoo.model.Chart> =
        chartService.getChartsByRange(symbols, interval, range, timezone)

    companion object {
        @JvmStatic
        fun buildTable(chart: com.github.kfinance.yahoo.model.Chart): String = _root_ide_package_.com.github.kfinance.yahoo.util.TableBuilder.buildFromChart(chart)
    }
}
