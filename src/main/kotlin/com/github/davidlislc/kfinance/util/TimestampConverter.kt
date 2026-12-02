package com.github.davidlislc.kfinance.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.logging.Logger

object TimestampConverter {
    private const val DEFAULT_TIMEZONE = "America/New_York"
    private val logger = Logger.getLogger(TimestampConverter::class.java.name)

    @JvmStatic
    @JvmOverloads
    fun convertTimestampToDate(timestamp: Long, format: String, timezone: String = DEFAULT_TIMEZONE): String {
        logger.fine("Entering convertTimestampToDate: timestamp=$timestamp, format=$format, timezone=$timezone")
        val date = Instant.ofEpochSecond(timestamp).atZone(ZoneId.of(timezone)).format(DateTimeFormatter.ofPattern(format))
        logger.fine("Leaving convertTimestampToDate: date=$date")
        return date
    }

    @JvmStatic
    @JvmOverloads
    fun convertTimestampsToDates(timestamps: List<Long>, format: String, timezone: String = DEFAULT_TIMEZONE): List<String> {
        logger.fine("Entering convertTimestampsToDates: count=${timestamps.size}, format=$format, timezone=$timezone")
        val dates = timestamps.map { convertTimestampToDate(it, format, timezone) }
        logger.fine("Leaving convertTimestampsToDates: count=${dates.size}")
        return dates
    }

    @JvmStatic
    @JvmOverloads
    fun convertDateToTimestamp(isoDate: String, timezone: String = DEFAULT_TIMEZONE): Long {
        logger.fine("Entering convertDateToTimestamp: isoDate=$isoDate, timezone=$timezone")
        val timestamp = try {
            LocalDate.parse(isoDate, DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay(ZoneId.of(timezone)).toEpochSecond()
        } catch (e: DateTimeParseException) {
            logger.log(java.util.logging.Level.WARNING, "Error parsing date: $isoDate", e)
            -1
        }
        logger.fine("Leaving convertDateToTimestamp: timestamp=$timestamp")
        return timestamp
    }
}
