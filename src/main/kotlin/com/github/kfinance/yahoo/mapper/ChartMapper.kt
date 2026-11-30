package com.github.kfinance.yahoo.mapper

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.kfinance.yahoo.model.AdjClose
import com.github.kfinance.yahoo.model.Chart
import com.github.kfinance.yahoo.model.Indicators
import com.github.kfinance.yahoo.model.Quote
import com.github.kfinance.yahoo.util.TimestampConverter
import java.io.IOException

object ChartMapper {
    private val objectMapper = ObjectMapper()

    @JvmStatic
    @Throws(IOException::class)
    fun buildChartFromJson(jsonStr: String, format: String): com.github.kfinance.yahoo.model.Chart =
        buildChart(jsonStr, format, null)

    @JvmStatic
    @Throws(IOException::class)
    fun buildChartFromJson(jsonStr: String, format: String, timezone: String): com.github.kfinance.yahoo.model.Chart =
        buildChart(jsonStr, format, timezone)

    private fun buildChart(jsonStr: String, format: String, timezone: String?): com.github.kfinance.yahoo.model.Chart {
        val result = objectMapper.readTree(jsonStr).at("/chart/result/0")
        val meta = result.at("/meta")
        val timestamps = result.at("/timestamp").map { it.asLong() }
        val indicatorNode = result.at("/indicators")
        val quoteNode = indicatorNode.at("/quote/0")
        val quote = _root_ide_package_.com.github.kfinance.yahoo.model.Quote().apply {
            open = _root_ide_package_.com.github.kfinance.yahoo.mapper.JsonConverter.convertJsonNodeToList(quoteNode.get("open"))
            high = _root_ide_package_.com.github.kfinance.yahoo.mapper.JsonConverter.convertJsonNodeToList(quoteNode.get("high"))
            low = _root_ide_package_.com.github.kfinance.yahoo.mapper.JsonConverter.convertJsonNodeToList(quoteNode.get("low"))
            close = _root_ide_package_.com.github.kfinance.yahoo.mapper.JsonConverter.convertJsonNodeToList(quoteNode.get("close"))
            volume = _root_ide_package_.com.github.kfinance.yahoo.mapper.JsonConverter.convertJsonNodeToListLong(quoteNode.get("volume"))
        }
        val indicators = _root_ide_package_.com.github.kfinance.yahoo.model.Indicators().apply {
            this.quote = listOf(quote)
            if (indicatorNode.has("adjclose")) {
                adjclose = listOf(_root_ide_package_.com.github.kfinance.yahoo.model.AdjClose().apply {
                    adjclose = _root_ide_package_.com.github.kfinance.yahoo.mapper.JsonConverter.convertJsonNodeToList(indicatorNode.at("/adjclose/0").get("adjclose"))
                })
            }
        }
        return _root_ide_package_.com.github.kfinance.yahoo.model.Chart().apply {
            symbol = meta.get("symbol").asText()
            currency = meta.get("currency").asText()
            exchangeTimezoneName = meta.get("exchangeTimezoneName").asText()
            timestamp = if (timezone == null) {
                _root_ide_package_.com.github.kfinance.yahoo.util.TimestampConverter.convertTimestampsToDates(timestamps, format)
            } else {
                _root_ide_package_.com.github.kfinance.yahoo.util.TimestampConverter.convertTimestampsToDates(timestamps, format, timezone)
            }
            this.indicators = indicators
        }
    }
}
