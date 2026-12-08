package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.dto.defaultValues.BooleanDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToLanguageTag
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToLocale
import java.util.Locale

fun MutableMap<Locale, Boolean>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { BooleanDefaultValuesDto(it.mapKeysToLanguageTag()) }


fun BooleanDefaultValuesDto.toEntity() = this.asMap().mapKeysToLocale().toMutableMap()