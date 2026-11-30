package com.github.kfinance.yahoo.model

class Indicators {
    var quote: List<com.github.kfinance.yahoo.model.Quote>? = null
    var adjclose: List<com.github.kfinance.yahoo.model.AdjClose>? = null

    override fun toString() = "Indicators{quote=$quote, adjclose=$adjclose}"
}
