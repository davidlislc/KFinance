package com.github.kfinance.yahoo.model

class Chart {
    var symbol: String? = null
    var currency: String? = null
    var exchangeTimezoneName: String? = null
    var timestamp: List<String>? = null
    var indicators: com.github.kfinance.yahoo.model.Indicators? = null

    override fun toString() = "Chart{symbol='$symbol', currency='$currency', exchangeTimezoneName='$exchangeTimezoneName', timestamp=$timestamp, indicators=$indicators}"
}
