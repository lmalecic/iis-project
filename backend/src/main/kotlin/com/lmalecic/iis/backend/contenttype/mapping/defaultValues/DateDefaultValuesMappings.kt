package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.dto.defaultValues.DateDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToString
import java.time.OffsetDateTime
import java.util.Locale

fun MutableMap<Locale, OffsetDateTime>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { DateDefaultValuesDto(it.mapKeysToString()) }
