package com.github.kfinance.yahoo.client

import com.github.kfinance.yahoo.mapper.ChartMapper
import com.github.kfinance.yahoo.model.Chart
import java.io.IOException
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse

open class YahooApiClient @JvmOverloads constructor(private val httpClient: HttpClient = HttpClient.newHttpClient()) {
    @JvmOverloads
    @Throws(IOException::class, InterruptedException::class)
    open fun sendChartRequest(request: HttpRequest, format: String, timezone: String? = null): Chart {
        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() != 200) {
            throw IOException("Yahoo Finance API request failed with HTTP status code: ${response.statusCode()}")
        }
        return if (timezone == null) {
            ChartMapper.buildChartFromJson(response.body(), format)
        } else {
            ChartMapper.buildChartFromJson(response.body(), format, timezone)
        }
    }
}
