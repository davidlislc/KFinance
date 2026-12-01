package com.github.davidlislc.kfinance.model

import java.time.LocalDateTime

data class PriceBar(
    val low: Double?,
    val high: Double?,
    val open: Double?,
    val close: Double?,
    val ticker: String,
    val tradeTime: LocalDateTime,
    val volume: Long?
)