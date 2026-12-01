package com.github.davidlislc.kfinance.mapper

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.davidlislc.kfinance.model.AdjClose
import com.github.davidlislc.kfinance.model.Chart
import com.github.davidlislc.kfinance.model.Indicators
import com.github.davidlislc.kfinance.model.Quote
import com.github.davidlislc.kfinance.util.TimestampConverter
import java.io.IOException

object ChartMapper {
    private val objectMapper = ObjectMapper()

    @JvmStatic
    @Throws(IOException::class)
    fun buildChartFromJson(jsonStr: String, format: String): Chart =
        buildChart(jsonStr, format, null)

    @JvmStatic
    @Throws(IOException::class)
    fun buildChartFromJson(jsonStr: String, format: String, timezone: String): Chart =
        buildChart(jsonStr, format, timezone)

    private fun buildChart(jsonStr: String, format: String, timezone: String?): Chart {
        val result = objectMapper.readTree(jsonStr).at("/chart/result/0")
        val meta = result.at("/meta")
        val timestamps = result.at("/timestamp").map { it.asLong() }
        val indicatorNode = result.at("/indicators")
        val quoteNode = indicatorNode.at("/quote/0")
        val quote = Quote().apply {
            open = JsonConverter.convertJsonNodeToList(quoteNode.get("open"))
            high = JsonConverter.convertJsonNodeToList(quoteNode.get("high"))
            low = JsonConverter.convertJsonNodeToList(quoteNode.get("low"))
            close = JsonConverter.convertJsonNodeToList(quoteNode.get("close"))
            volume = JsonConverter.convertJsonNodeToListLong(quoteNode.get("volume"))
        }
        val indicators = Indicators().apply {
            this.quote = listOf(quote)
            if (indicatorNode.has("adjclose")) {
                adjclose = listOf(AdjClose().apply {
                    adjclose = JsonConverter.convertJsonNodeToList(indicatorNode.at("/adjclose/0").get("adjclose"))
                })
            }
        }
        return Chart().apply {
            symbol = meta.get("symbol").asText()
            currency = meta.get("currency").asText()
            exchangeTimezoneName = meta.get("exchangeTimezoneName").asText()
            timestamp = if (timezone == null) {
                TimestampConverter.convertTimestampsToDates(timestamps, format)
            } else {
                TimestampConverter.convertTimestampsToDates(timestamps, format, timezone)
            }
            this.indicators = indicators
        }
    }
}
