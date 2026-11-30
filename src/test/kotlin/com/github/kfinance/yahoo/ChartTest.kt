package com.github.kfinance.yahoo

import com.github.kfinance.yahoo.mapper.ChartMapper
import com.github.kfinance.yahoo.model.Chart
import com.github.kfinance.yahoo.util.TimestampConverter
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ChartTest {
    private val json = """
        {"chart":{"result":[{"meta":{"currency":"USD","symbol":"AAPL","exchangeTimezoneName":"America/New_York"},
          "timestamp":[1704121200,1704207600],
          "indicators":{"quote":[{"open":[185.1,null],"high":[186,185.5],"low":[184,183.1],
            "close":[185.6,184.9],"volume":[50000000,null]}],
            "adjclose":[{"adjclose":[185,184.3]}]}}]}}
    """.trimIndent()

    @Test
    fun mapsChartAndNullableValues() {
        val chart = ChartMapper.buildChartFromJson(json, "yyyy-MM-dd HH:mm", "UTC")
        assertEquals("AAPL", chart.symbol)
        assertEquals("USD", chart.currency)
        assertEquals("America/New_York", chart.exchangeTimezoneName)
        assertEquals(listOf("2024-01-01 15:00", "2024-01-02 15:00"), chart.timestamp)
        val quote = chart.indicators!!.quote!![0]
        assertEquals(listOf(185.1, null), quote.open)
        assertEquals(listOf(50000000L, null), quote.volume)
        assertEquals(listOf(185.0, 184.3), chart.indicators!!.adjclose!![0].adjclose)
        assertTrue(YahooFinanceAPI.buildTable(chart).contains("Adj Close"))
    }

    @Test
    fun mapsChartWithoutAdjustedClose() {
        val withoutAdj = json.replace(",\n    \"adjclose\":[{\"adjclose\":[185,184.3]}]", "")
        val chart = ChartMapper.buildChartFromJson(withoutAdj, "yyyy-MM-dd")
        assertNull(chart.indicators!!.adjclose)
        assertFalse(YahooFinanceAPI.buildTable(chart).contains("Adj Close"))
        assertEquals("Chart has no data to show.", YahooFinanceAPI.buildTable(Chart()))
    }

    @Test
    fun convertsDatesUsingDefaultAndSpecifiedTimezones() {
        assertEquals(1236657600L, TimestampConverter.convertDateToTimestamp("2009-03-10"))
        assertEquals(listOf("2009-03-10", "2009-03-11"),
            TimestampConverter.convertTimestampsToDates(listOf(1236657600L, 1236744000L), "yyyy-MM-dd"))
        assertEquals("2009-03-10 04:00", TimestampConverter.convertTimestampToDate(1236657600L, "yyyy-MM-dd HH:mm", "UTC"))
        assertEquals(1236643200L, TimestampConverter.convertDateToTimestamp("2009-03-10", "UTC"))
    }
}
