package com.github.davidlislc.kfinance.mapper

import com.fasterxml.jackson.databind.JsonNode

object JsonConverter {
    @JvmStatic
    fun convertJsonNodeToList(node: JsonNode?): List<Double?> =
        if (node != null && node.isArray) node.map { if (it.isNull) null else it.asDouble() } else emptyList()

    @JvmStatic
    fun convertJsonNodeToListLong(node: JsonNode?): List<Long?> =
        if (node != null && node.isArray) node.map { if (it.isNull) null else it.asLong() } else emptyList()
}
