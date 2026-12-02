package com.github.davidlislc.kfinance.mapper

import com.fasterxml.jackson.databind.JsonNode
import java.util.logging.Logger

object JsonConverter {
    private val logger = Logger.getLogger(JsonConverter::class.java.name)

    @JvmStatic
    fun convertJsonNodeToList(node: JsonNode?): List<Double?> {
        logger.fine("Entering convertJsonNodeToList")
        val values = if (node != null && node.isArray) node.map { if (it.isNull) null else it.asDouble() } else emptyList()
        logger.fine("Leaving convertJsonNodeToList: count=${values.size}")
        return values
    }

    @JvmStatic
    fun convertJsonNodeToListLong(node: JsonNode?): List<Long?> {
        logger.fine("Entering convertJsonNodeToListLong")
        val values = if (node != null && node.isArray) node.map { if (it.isNull) null else it.asLong() } else emptyList()
        logger.fine("Leaving convertJsonNodeToListLong: count=${values.size}")
        return values
    }
}
