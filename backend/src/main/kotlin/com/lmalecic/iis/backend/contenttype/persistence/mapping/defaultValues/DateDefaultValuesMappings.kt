package com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.DateDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLanguageTag
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLocale
import java.time.OffsetDateTime
import java.util.Locale

fun MutableMap<Locale, OffsetDateTime>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { DateDefaultValuesDto(it.mapKeysToLanguageTag()) }

fun DateDefaultValuesDto.toEntity() = this.asMap().mapKeysToLocale().toMutableMap()