package com.github.davidlislc.kfinance

import com.github.davidlislc.kfinance.service.ChartService
import com.github.davidlislc.kfinance.service.PriceBarService
import kotlin.system.exitProcess

object SmokeTest {
    @JvmStatic
    fun main(args: Array<String>) {
        val symbol = args.firstOrNull() ?: "AAPL"
        val chartService = ChartService()
        val priceBarService = PriceBarService()
        val symbols = listOf(symbol, "MSFT").distinct()

        val result = chartService.getChartByRange(symbol, "1h", "1d", "America/New_York")
        report("Range query", result) {
            println(it)
        }

        report("Period query", chartService.getChartByPeriod(symbol, "5d", "2024-03-01", "2024-04-01")) {
            println(it)
        }

        val result1 = chartService.getChartsByRange(symbols, "1d", "5d")
        report("Multiple-symbol query", result1) {
            charts -> charts.forEach { println(it) }
        }

        val result2 = priceBarService.getChartByRange(symbol, "1h", "1d", "America/New_York")
        report("Price bar range", result2) {
            it.forEach(::println)
        }
        report("Price bar period", priceBarService.getChartByPeriod(symbol, "5d", "2024-03-01", "2024-04-01")) {
            it.forEach(::println)
        }
        report("Multiple-symbol price bar range", priceBarService.getChartsByRange(symbols, "1d", "5d")) {
            it.forEachIndexed { index, bars -> println("${symbols[index]}: $bars") }
        }
        report("Multiple-symbol price bar period", priceBarService.getChartsByPeriod(symbols, "5d", "2024-03-01", "2024-04-01")) {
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
