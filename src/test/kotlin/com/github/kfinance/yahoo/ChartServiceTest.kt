package com.github.kfinance.yahoo

import com.github.kfinance.yahoo.client.YahooApiClient
import com.github.kfinance.yahoo.model.Chart
import com.github.kfinance.yahoo.service.ChartService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.IOException
import java.net.http.HttpRequest
import java.util.concurrent.CompletionException
import java.util.concurrent.Executors

class ChartServiceTest {
    private class RecordingClient : YahooApiClient() {
        var request: HttpRequest? = null
        var format: String? = null
        var timezone: String? = null

        override fun sendChartRequest(request: HttpRequest, format: String, timezone: String?): Chart {
            this.request = request
            this.format = format
            this.timezone = timezone
            val symbol = request.uri().path.substringAfterLast('/')
            if (symbol == "FAIL") throw IOException("failure")
            return Chart().apply { this.symbol = symbol }
        }
    }

    @Test
    fun buildsRequestsAndPreservesConcurrentOrderAndFailures() {
        val client = RecordingClient()
        val executor = Executors.newSingleThreadExecutor()
        try {
            val api = YahooFinanceAPI(ChartService(client, executor))
            api.getChartByRange("AAPL", "invalid", null, "UTC")
            assertEquals(
                "https://query1.finance.yahoo.com/v8/finance/chart/AAPL?interval=1d&range=5d",
                client.request!!.uri().toString()
            )
            assertEquals("yyyy-MM-dd", client.format)
            assertEquals("UTC", client.timezone)
            api.getChartByPeriod("AAPL", "1h", "2009-03-10", "2009-03-11")
            assertEquals("interval=1h&period1=1236657600&period2=1236744000", client.request!!.uri().query)
            assertEquals("yyyy-MM-dd HH:mm", client.format)
            assertEquals(
                listOf("MSFT", "AAPL"),
                api.getChartsByRange(listOf("MSFT", "AAPL"), "1d", "5d").map { it.symbol })
            assertEquals(
                listOf("MSFT", "AAPL"),
                api.getChartsByPeriod(listOf("MSFT", "AAPL"), "1d", "2009-03-10", "2009-03-11").map { it.symbol })
            val error = assertThrows(CompletionException::class.java) {
                api.getChartsByRange(listOf("FAIL"), "1d", "5d")
            }
            assertTrue(error.cause is IllegalStateException)
            assertTrue(error.cause!!.cause is IOException)
        } finally {
            executor.shutdownNow()
        }
    }
}
