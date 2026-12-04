package com.lmalecic.iis.backend.contenttype.importing

data class ImportResult(
    val success: Boolean,
    val errors: List<String>? = null
)
