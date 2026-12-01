package com.github.davidlislc.kfinance.client

import com.github.davidlislc.kfinance.mapper.ChartMapper
import java.io.IOException
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.DateTimeException

open class YahooApiClient @JvmOverloads constructor(private val httpClient: HttpClient = HttpClient.newHttpClient()) {
    @JvmOverloads
    open fun sendChartRequest(request: HttpRequest, format: String, timezone: String? = null): Result<com.github.davidlislc.kfinance.model.Chart> =
        try {
            val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() != 200) {
                Result.failure(IOException("Yahoo Finance API request failed with HTTP status code: ${response.statusCode()}"))
            } else {
                val chart = if (timezone == null) {
                    ChartMapper.buildChartFromJson(response.body(), format)
                } else {
                    ChartMapper.buildChartFromJson(response.body(), format, timezone)
                }
                Result.success(chart)
            }
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            Result.failure(e)
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: DateTimeException) {
            Result.failure(e)
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        }
}
