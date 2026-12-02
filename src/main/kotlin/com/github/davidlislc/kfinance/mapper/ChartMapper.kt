package com.github.davidlislc.kfinance.mapper

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.davidlislc.kfinance.model.AdjClose
import com.github.davidlislc.kfinance.model.Chart
import com.github.davidlislc.kfinance.model.Indicators
import com.github.davidlislc.kfinance.model.Quote
import com.github.davidlislc.kfinance.util.TimestampConverter
import java.io.IOException
import java.util.logging.Logger

object ChartMapper {
    private val objectMapper = ObjectMapper()
    private val logger = Logger.getLogger(ChartMapper::class.java.name)

    @JvmStatic
    @Throws(IOException::class)
    fun buildChartFromJson(jsonStr: String, format: String): Chart {
        logger.fine("Entering buildChartFromJson: format=$format")
        val chart = buildChart(jsonStr, format, null)
        logger.fine("Leaving buildChartFromJson")
        return chart
    }

    @JvmStatic
    @Throws(IOException::class)
    fun buildChartFromJson(jsonStr: String, format: String, timezone: String): Chart {
        logger.fine("Entering buildChartFromJson: format=$format, timezone=$timezone")
        val chart = buildChart(jsonStr, format, timezone)
        logger.fine("Leaving buildChartFromJson")
        return chart
    }

    private fun buildChart(jsonStr: String, format: String, timezone: String?): Chart {
        logger.fine("Entering buildChart: format=$format, timezone=$timezone")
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
        val chart = Chart().apply {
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
        logger.fine("Leaving buildChart: symbol=${chart.symbol}")
        return chart
    }
}
