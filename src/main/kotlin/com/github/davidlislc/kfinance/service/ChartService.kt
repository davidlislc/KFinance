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

class ChartService @JvmOverloads constructor(
    private val apiClient: YahooApiClient = YahooApiClient(),
    private val executor: ExecutorService = ForkJoinPool.commonPool()
) {
    @JvmOverloads
    fun getChartByRange(symbol: String, interval: String?, range: String?, timezone: String? = null): Result<Chart> {
        val validInterval = validateInterval(interval)
        val validRange = if (range in VALID_RANGES) range else "5d"
        val request = buildRequest("${encodePathSegment(symbol)}?interval=$validInterval&range=$validRange")
        return apiClient.sendChartRequest(request, getFormat(validInterval), timezone)
    }

    @JvmOverloads
    fun getChartsByRange(
        symbols: List<String>,
        interval: String?,
        range: String?,
        timezone: String? = null
    ): Result<List<Chart>> =
        fetchCharts(symbols) { getChartByRange(it, interval, range, timezone) }

    @JvmOverloads
    fun getChartByPeriod(
        symbol: String,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): Result<Chart> {
        val validInterval = validateInterval(interval)
        val start = TimestampConverter.convertDateToTimestamp(period1)
        val end = TimestampConverter.convertDateToTimestamp(period2)
        val request = buildRequest("${encodePathSegment(symbol)}?interval=$validInterval&period1=$start&period2=$end")
        return apiClient.sendChartRequest(request, getFormat(validInterval), timezone)
    }

    @JvmOverloads
    fun getChartsByPeriod(
        symbols: List<String>,
        interval: String?,
        period1: String,
        period2: String,
        timezone: String? = null
    ): Result<List<Chart>> =
        fetchCharts(symbols) { getChartByPeriod(it, interval, period1, period2, timezone) }

    private fun fetchCharts(symbols: List<String>, fetch: (String) -> Result<Chart>): Result<List<Chart>> {
        val futures = try {
            symbols.map { symbol -> CompletableFuture.supplyAsync({ fetch(symbol) }, executor) }
        } catch (e: RejectedExecutionException) {
            return Result.failure(e)
        }

        val results = try {
            futures.map { it.join() }
        } catch (e: CompletionException) {
            return Result.failure(e.cause ?: e)
        } catch (e: CancellationException) {
            return Result.failure(e)
        }

        val failure = results.firstNotNullOfOrNull { it.exceptionOrNull() }
        return if (failure == null) {
            Result.success(results.map { it.getOrThrow() })
        } else {
            Result.failure(failure)
        }
    }

    private fun validateInterval(interval: String?): String =
        if (interval in VALID_INTERVALS) interval!! else "1d"

    private fun getFormat(interval: String): String =
        if (VALID_INTERVALS.indexOf(interval) < VALID_INTERVALS.indexOf("1d")) "yyyy-MM-dd HH:mm" else "yyyy-MM-dd"

    private fun buildRequest(path: String): HttpRequest = HttpRequest.newBuilder()
        .uri(URI.create(BASE_URL + path))
        .header("User-Agent", USER_AGENT)
        .header("Accept", "*/*")
        .build()

    private fun encodePathSegment(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20")

    companion object {
        private const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
        private const val BASE_URL = "https://query1.finance.yahoo.com/v8/finance/chart/"
        private val VALID_INTERVALS = listOf("1m", "2m", "5m", "15m", "30m", "60m", "90m", "1h", "1d", "5d", "1wk", "1mo", "3mo")
        private val VALID_RANGES = listOf("1d", "5d", "1mo", "3mo", "6mo", "1y", "2y", "5y", "10y", "ytd", "max")
    }
}
