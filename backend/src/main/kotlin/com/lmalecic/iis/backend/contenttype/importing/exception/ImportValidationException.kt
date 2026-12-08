package com.lmalecic.iis.backend.contenttype.importing.exception

data class ImportValidationError(
    val message: String,
    val line: Int? = null,
    val column: Int? = null,
    val path: String? = null,
)

class ImportValidationException(
    val errors: List<ImportValidationError>,
    cause: Throwable? = null,
) : RuntimeException("The import document is invalid.", cause)
