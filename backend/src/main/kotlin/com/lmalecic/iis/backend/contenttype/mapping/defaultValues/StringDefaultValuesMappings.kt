package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.dto.defaultValues.StringDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToLanguageTag
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToLocale
import java.util.Locale

fun MutableMap<Locale, String>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { StringDefaultValuesDto(it.mapKeysToLanguageTag()) }

fun StringDefaultValuesDto.toEntity() = this.asMap().mapKeysToLocale().toMutableMap()
