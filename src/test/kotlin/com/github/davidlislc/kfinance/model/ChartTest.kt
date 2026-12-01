package com.github.davidlislc.kfinance.model

import java.time.LocalDateTime
import java.time.format.DateTimeParseException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ChartTest {
    private fun chartWithTimestamp(timestamp: String) = Chart().apply {
        symbol = "TEST"
        this.timestamp = listOf(timestamp)
        indicators = Indicators().apply {
            quote = listOf(Quote().apply { close = listOf(42.0) })
        }
    }

    @Test
    fun `date-only timestamp becomes midnight`() {
        val bar = chartWithTimestamp("2026-11-24").toPriceBars().single()

        assertEquals(LocalDateTime.of(2026, 11, 24, 0, 0), bar.tradeTime)
    }

    @Test
    fun `intraday timestamp retains its time`() {
        val bar = chartWithTimestamp("2026-11-24 15:30").toPriceBars().single()

        assertEquals(LocalDateTime.of(2026, 11, 24, 15, 30), bar.tradeTime)
    }

    @Test
    fun `invalid timestamp fails`() {
        assertThrows(DateTimeParseException::class.java) {
            chartWithTimestamp("2026-11-24 15").toPriceBars()
        }
    }
}
