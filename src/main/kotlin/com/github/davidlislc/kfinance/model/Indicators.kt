package com.github.davidlislc.kfinance.model

class Indicators {
    var quote: List<Quote>? = null
    var adjclose: List<AdjClose>? = null

    override fun toString() = "Indicators{quote=$quote, adjclose=$adjclose}"
}
