package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.NumberDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToLanguageTag
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToLocale
import java.math.BigDecimal
import java.util.Locale

fun MutableMap<Locale, BigDecimal>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { NumberDefaultValuesDto(it.mapKeysToLanguageTag()) }

fun NumberDefaultValuesDto.toEntity() = this.asMap().mapKeysToLocale().toMutableMap()