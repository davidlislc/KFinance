package com.github.kfinance.yahoo

import com.github.kfinance.yahoo.client.YahooApiClient
import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.io.IOException
import java.net.InetSocketAddress
import java.net.URI
import java.net.http.HttpRequest

class YahooApiClientTest {
    @Test
    fun handlesSuccessfulAndFailedResponses() {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/chart") { exchange ->
            val body = """
                {"chart":{"result":[{"meta":{"symbol":"AAPL","currency":"USD","exchangeTimezoneName":"America/New_York"},
                "timestamp":[0],"indicators":{"quote":[{"open":[1],"high":[2],"low":[1],"close":[2],"volume":[3]}]}}]}}
            """.trimIndent().toByteArray()
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        server.createContext("/error") { exchange ->
            exchange.sendResponseHeaders(429, -1)
            exchange.close()
        }
        server.start()
        try {
            val client = YahooApiClient()
            val base = "http://127.0.0.1:${server.address.port}"
            val chart = client.sendChartRequest(HttpRequest.newBuilder(URI.create("$base/chart")).build(), "yyyy-MM-dd HH:mm", "UTC")
            assertEquals("AAPL", chart.symbol)
            assertEquals(listOf("1970-01-01 00:00"), chart.timestamp)
            val error = assertThrows(IOException::class.java) {
                client.sendChartRequest(HttpRequest.newBuilder(URI.create("$base/error")).build(), "yyyy-MM-dd")
            }
            assertEquals("Yahoo Finance API request failed with HTTP status code: 429", error.message)
        } finally {
            server.stop(0)
        }
    }
}
