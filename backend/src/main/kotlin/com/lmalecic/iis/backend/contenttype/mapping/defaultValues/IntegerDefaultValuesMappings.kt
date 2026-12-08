package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.dto.defaultValues.IntegerDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToLanguageTag
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToLocale
import java.util.Locale

fun MutableMap<Locale, Long>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { IntegerDefaultValuesDto(it.mapKeysToLanguageTag()) }

fun IntegerDefaultValuesDto.toEntity() = this.asMap().mapKeysToLocale().toMutableMap()