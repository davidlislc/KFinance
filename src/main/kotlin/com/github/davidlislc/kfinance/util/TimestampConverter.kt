package com.github.davidlislc.kfinance.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

object TimestampConverter {
    private const val DEFAULT_TIMEZONE = "America/New_York"

    @JvmStatic
    @JvmOverloads
    fun convertTimestampToDate(timestamp: Long, format: String, timezone: String = DEFAULT_TIMEZONE): String =
        Instant.ofEpochSecond(timestamp).atZone(ZoneId.of(timezone)).format(DateTimeFormatter.ofPattern(format))

    @JvmStatic
    @JvmOverloads
    fun convertTimestampsToDates(timestamps: List<Long>, format: String, timezone: String = DEFAULT_TIMEZONE): List<String> =
        timestamps.map { convertTimestampToDate(it, format, timezone) }

    @JvmStatic
    @JvmOverloads
    fun convertDateToTimestamp(isoDate: String, timezone: String = DEFAULT_TIMEZONE): Long =
        try {
            LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay(ZoneId.of(timezone)).toEpochSecond()
        } catch (e: DateTimeParseException) {
            System.err.println("Error parsing date: $isoDate")
            e.printStackTrace()
            -1
        }
}
