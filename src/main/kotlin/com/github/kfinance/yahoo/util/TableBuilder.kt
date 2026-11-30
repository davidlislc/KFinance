package com.github.kfinance.yahoo.util

import com.github.kfinance.yahoo.model.Chart


object TableBuilder {
    @JvmStatic
    fun buildFromChart(chart: Chart): String {
        val timestamps = chart.timestamp
        val indicators = chart.indicators
        val quotes = indicators?.quote
        if (timestamps.isNullOrEmpty() || quotes.isNullOrEmpty()) return "Chart has no data to show."

        val quote = quotes[0]
        val adjCloses = indicators.adjclose?.firstOrNull()?.adjclose
        val table = StringBuilder()
        if (adjCloses != null) {
            table.append(String.format("%-20s %-10s %-10s %-10s %-10s %-10s %-10s\n", "Date", "Open", "High", "Low", "Close", "Adj Close", "Volume"))
        } else {
            table.append(String.format("%-20s %-10s %-10s %-10s %-10s %-10s\n", "Date", "Open", "High", "Low", "Close", "Volume"))
        }
        table.append("--------------------------------------------------------------------------------------\n")
        for (i in timestamps.indices) {
            if (adjCloses != null) {
                table.append(String.format("%-20s %-10.2f %-10.2f %-10.2f %-10.2f %-10.2f %-10d\n",
                    timestamps[i], quote.open!![i], quote.high!![i], quote.low!![i], quote.close!![i], adjCloses[i], quote.volume!![i]))
            } else {
                table.append(String.format("%-20s %-10.2f %-10.2f %-10.2f %-10.2f %-10d\n",
                    timestamps[i], quote.open!![i], quote.high!![i], quote.low!![i], quote.close!![i], quote.volume!![i]))
            }
        }
        return table.toString()
    }
}
