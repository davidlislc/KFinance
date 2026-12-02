package com.github.davidlislc.kfinance.service

import com.github.davidlislc.kfinance.model.PriceBar
import java.util.logging.Logger

class PriceBarService @JvmOverloads constructor(
    private val chartService: ChartService = ChartService()
) {
    private val logger = Logger.getLogger(PriceBarService::class.java.name)

    @JvmOverloads
    fun getChartByRange(
        symbol: String,
        interval: String?,
        range: String?,
        timezone: String? = null
    ): Result<List<PriceBar>> {
        logger.fine("Entering getChartByRange: symbol=$symbol, interval=$interval, range=$range, timezone=$timezone")
        val result = chartService.getChartByRange(symbol, interval, range, timezone)
            .mapCatching { it.toPriceBars() }
        logResult("getChartByRange", result)
        return result
    }

    @JvmOverloads
    fun getChartsByRange(
        symbols: List<String>,
        interval: String?,
        range: String?,
        timezone: String? = null
    ): Result<List<List<PriceBar>>> {
        logger.fine("Entering getChartsByRange: symbols=$symbols, interval=$interval, range=$range, timezone=$timezone")
        val result = chartService.getChartsByRange(symbols, interval, range, timezone)
            .mapCatching { charts -> charts.map { it.toPriceBars() } }
        logResult("getChartsByRange", result)
        return result
    }

    @JvmOverloads
    fun getChartByPeriod(
        symbol: String,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): Result<List<PriceBar>> {
        logger.fine("Entering getChartByPeriod: symbol=$symbol, interval=$interval, period1=$period1, period2=$period2, timezone=$timezone")
        val result = chartService.getChartByPeriod(symbol, interval, period1, period2, timezone)
            .mapCatching { it.toPriceBars() }
        logResult("getChartByPeriod", result)
        return result
    }

    @JvmOverloads
    fun getChartsByPeriod(
        symbols: List<String>,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): Result<List<List<PriceBar>>> {
        logger.fine("Entering getChartsByPeriod: symbols=$symbols, interval=$interval, period1=$period1, period2=$period2, timezone=$timezone")
        val result = chartService.getChartsByPeriod(symbols, interval, period1, period2, timezone)
            .mapCatching { charts -> charts.map { it.toPriceBars() } }
        logResult("getChartsByPeriod", result)
        return result
    }

    private fun <T> logResult(functionName: String, result: Result<T>) {
        result.fold(
            onSuccess = { logger.fine("$functionName completed successfully") },
            onFailure = { error -> logger.log(java.util.logging.Level.WARNING, "$functionName failed", error) }
        )
    }
}