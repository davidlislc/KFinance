package com.github.kfinance.yahoo

import kotlin.system.exitProcess
import com.github.kfinance.yahoo.service.ChartService
import com.github.kfinance.yahoo.service.PriceBarService

object SmokeTest {
    @JvmStatic
    fun main(args: Array<String>) {
        val symbol = args.firstOrNull() ?: "AAPL"
        val api = ChartService()
        val priceBars = PriceBarService()
        val symbols = listOf(symbol, "MSFT").distinct()

        val result = api.getChartByRange(symbol, "1h", "1d", "America/New_York")
        report("Range query", result) {
            println(it)
        }

        report("Period query", api.getChartByPeriod(symbol, "5d", "2024-03-01", "2024-04-01")) {
            println(it)
        }

        val result1 = api.getChartsByRange(symbols, "1d", "5d")
        report("Multiple-symbol query", result1) {
            charts -> charts.forEach { println(it) }
        }

        val result2 = priceBars.getChartByRange(symbol, "1h", "1d", "America/New_York")
        report("Price bar range", result2) {
            it.forEach(::println)
        }
        report("Price bar period", priceBars.getChartByPeriod(symbol, "5d", "2024-03-01", "2024-04-01")) {
            it.forEach(::println)
        }
        report("Multiple-symbol price bar range", priceBars.getChartsByRange(symbols, "1d", "5d")) {
            it.forEachIndexed { index, bars -> println("${symbols[index]}: $bars") }
        }
        report("Multiple-symbol price bar period", priceBars.getChartsByPeriod(symbols, "5d", "2024-03-01", "2024-04-01")) {
            it.forEachIndexed { index, bars -> println("${symbols[index]}: $bars") }
        }
    }

    private fun <T> report(label: String, result: Result<T>, print: (T) -> Unit) {
        result.fold(
            onSuccess = print,
            onFailure = { error ->
                System.err.println("$label failed: ${error.message}")
                exitProcess(1)
            }
        )
    }
}
