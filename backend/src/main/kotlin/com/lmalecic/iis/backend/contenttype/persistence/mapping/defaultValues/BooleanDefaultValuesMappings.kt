package com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.BooleanDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLanguageTag
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLocale
import java.util.Locale

fun MutableMap<Locale, Boolean>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { BooleanDefaultValuesDto(it.mapKeysToLanguageTag()) }


fun BooleanDefaultValuesDto.toEntity() = this.asMap().mapKeysToLocale().toMutableMap()