package com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.StringDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLanguageTag
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLocale
import java.util.Locale

fun MutableMap<Locale, String>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { StringDefaultValuesDto(it.mapKeysToLanguageTag()) }

fun StringDefaultValuesDto.toEntity() = this.asMap().mapKeysToLocale().toMutableMap()
