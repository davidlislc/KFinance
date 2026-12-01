package com.github.davidlislc.kfinance.model

class Quote {
    var low: List<Double?>? = null
    var volume: List<Long?>? = null
    var open: List<Double?>? = null
    var high: List<Double?>? = null
    var close: List<Double?>? = null

    override fun toString() = "Quote{low=$low, volume=$volume, open=$open, high=$high, close=$close}"
}
