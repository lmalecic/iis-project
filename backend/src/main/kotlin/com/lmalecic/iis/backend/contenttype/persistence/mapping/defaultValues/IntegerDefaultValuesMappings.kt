package com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.IntegerDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLanguageTag
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLocale
import java.util.Locale

fun MutableMap<Locale, Long>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { IntegerDefaultValuesDto(it.mapKeysToLanguageTag()) }

fun IntegerDefaultValuesDto.toEntity() = this.asMap().mapKeysToLocale().toMutableMap()