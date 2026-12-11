package com.lmalecic.iis.client.contenttype

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import tools.jackson.databind.JsonNode

@JsonIgnoreProperties(ignoreUnknown = true)
data class ImportValidationFailedResponse(
    val detail: String,
    val errors: List<ValidationError>
)

data class ValidationError(
    val message: String,
    val line: Int? = null,
    val column: Int? = null,
    val path: String? = null,
) {
    fun toDisplayMessage(): String {
        val location = when {
            line != null && column != null -> "Line $line, Column $column"
            path != null -> path
            else -> null
        }
        return if (location == null) message else "[$location]\n$message"
    }
}