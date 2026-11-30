package com.github.kfinance.yahoo

import com.github.kfinance.yahoo.service.ChartService
import kotlin.system.exitProcess

object SmokeTest {
    @JvmStatic
    fun main(args: Array<String>) {
        val symbol = args.firstOrNull() ?: "AAPL"
        //val chartService: ChartService = ChartService()
        val api = ChartService()

        report("Range query", api.getChartByRange(symbol, "1h", "1d", "America/New_York")) {
            println(it)
        }

        report("Period query", api.getChartByPeriod(symbol, "5d", "2024-03-01", "2024-04-01")) {
            println(it)
        }

        report("Multiple-symbol query", api.getChartsByRange(listOf(symbol, "MSFT").distinct(), "1d", "5d")) {
            charts -> charts.forEach { println(it) }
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
