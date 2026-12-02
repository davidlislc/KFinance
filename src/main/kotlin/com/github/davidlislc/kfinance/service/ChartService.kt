package com.github.davidlislc.kfinance.service

import com.github.davidlislc.kfinance.client.YahooApiClient
import com.github.davidlislc.kfinance.model.Chart
import com.github.davidlislc.kfinance.util.TimestampConverter
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpRequest
import java.nio.charset.StandardCharsets
import java.util.concurrent.CancellationException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.RejectedExecutionException
import java.util.logging.Logger

class ChartService @JvmOverloads constructor(
    private val apiClient: YahooApiClient = YahooApiClient(),
    private val executor: ExecutorService = ForkJoinPool.commonPool()
) {
    private val logger = Logger.getLogger(ChartService::class.java.name)

    @JvmOverloads
    fun getChartByRange(symbol: String, interval: String?, range: String?, timezone: String? = null): Result<Chart> {
        logger.fine("Entering getChartByRange: symbol=$symbol, interval=$interval, range=$range, timezone=$timezone")
        val validInterval = validateInterval(interval)
        val validRange = if (range in VALID_RANGES) range else "5d"
        val request = buildRequest("${encodePathSegment(symbol)}?interval=$validInterval&range=$validRange")
        val result = apiClient.sendChartRequest(request, getFormat(validInterval), timezone)
        logResult("getChartByRange", result)
        return result
    }

    @JvmOverloads
    fun getChartsByRange(
        symbols: List<String>,
        interval: String?,
        range: String?,
        timezone: String? = null
    ): Result<List<Chart>> {
        logger.fine("Entering getChartsByRange: symbols=$symbols, interval=$interval, range=$range, timezone=$timezone")
        val result = fetchCharts(symbols) { getChartByRange(it, interval, range, timezone) }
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
    ): Result<Chart> {
        logger.fine("Entering getChartByPeriod: symbol=$symbol, interval=$interval, period1=$period1, period2=$period2, timezone=$timezone")
        val validInterval = validateInterval(interval)
        val start = TimestampConverter.convertDateToTimestamp(period1)
        val end = TimestampConverter.convertDateToTimestamp(period2)
        val request = buildRequest("${encodePathSegment(symbol)}?interval=$validInterval&period1=$start&period2=$end")
        val result = apiClient.sendChartRequest(request, getFormat(validInterval), timezone)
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
    ): Result<List<Chart>> {
        logger.fine("Entering getChartsByPeriod: symbols=$symbols, interval=$interval, period1=$period1, period2=$period2, timezone=$timezone")
        val result = fetchCharts(symbols) { getChartByPeriod(it, interval, period1, period2, timezone) }
        logResult("getChartsByPeriod", result)
        return result
    }

    private fun fetchCharts(symbols: List<String>, fetch: (String) -> Result<Chart>): Result<List<Chart>> {
        logger.fine("Entering fetchCharts: count=${symbols.size}")
        val futures = try {
            symbols.map { symbol -> CompletableFuture.supplyAsync({ fetch(symbol) }, executor) }
        } catch (e: RejectedExecutionException) {
            logger.log(java.util.logging.Level.WARNING, "fetchCharts rejected by executor", e)
            return Result.failure(e)
        }

        val results = try {
            futures.map { it.join() }
        } catch (e: CompletionException) {
            logger.log(java.util.logging.Level.WARNING, "fetchCharts failed while joining futures", e)
            return Result.failure(e.cause ?: e)
        } catch (e: CancellationException) {
            logger.log(java.util.logging.Level.WARNING, "fetchCharts was cancelled", e)
            return Result.failure(e)
        }

        val failure = results.firstNotNullOfOrNull { it.exceptionOrNull() }
        return if (failure == null) {
            val charts = results.map { it.getOrThrow() }
            logger.fine("fetchCharts completed successfully: count=${charts.size}")
            Result.success(charts)
        } else {
            logger.log(java.util.logging.Level.WARNING, "fetchCharts completed with a failure", failure)
            Result.failure(failure)
        }
    }

    private fun validateInterval(interval: String?): String {
        logger.fine("Entering validateInterval: interval=$interval")
        val validInterval = if (interval in VALID_INTERVALS) interval!! else "1d"
        logger.fine("Leaving validateInterval: validInterval=$validInterval")
        return validInterval
    }

    private fun getFormat(interval: String): String {
        logger.fine("Entering getFormat: interval=$interval")
        val format = if (VALID_INTERVALS.indexOf(interval) < VALID_INTERVALS.indexOf("1d")) "yyyy-MM-dd HH:mm" else "yyyy-MM-dd"
        logger.fine("Leaving getFormat: format=$format")
        return format
    }

    private fun buildRequest(path: String): HttpRequest {
        logger.fine("Entering buildRequest: path=$path")
        val request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + path))
            .header("User-Agent", USER_AGENT)
            .header("Accept", "*/*")
            .build()
        logger.fine("Leaving buildRequest")
        return request
    }

    private fun encodePathSegment(value: String): String {
        logger.fine("Entering encodePathSegment")
        val encoded = URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20")
        logger.fine("Leaving encodePathSegment")
        return encoded
    }

    private fun <T> logResult(functionName: String, result: Result<T>) {
        result.fold(
            onSuccess = { logger.fine("$functionName completed successfully") },
            onFailure = { error -> logger.log(java.util.logging.Level.WARNING, "$functionName failed", error) }
        )
    }

    companion object {
        private const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        private const val BASE_URL = "https://query1.finance.yahoo.com/v8/finance/chart/"
        private val VALID_INTERVALS = listOf("1m", "2m", "5m", "15m", "30m", "60m", "90m", "1h", "1d", "5d", "1wk", "1mo", "3mo")
        private val VALID_RANGES = listOf("1d", "5d", "1mo", "3mo", "6mo", "1y", "2y", "5y", "10y", "ytd", "max")
    }
}
