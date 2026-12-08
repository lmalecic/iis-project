package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.dto.defaultValues.StringArrayDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.dto.defaultValues.StringDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToString
import com.lmalecic.iis.backend.contenttype.persistence.entity.localeDefaults.SymbolArrayLocaleDefaults
import java.util.Locale

fun MutableMap<Locale, String>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { StringDefaultValuesDto(it.mapKeysToString()) }

fun MutableMap<Locale, SymbolArrayLocaleDefaults>.toDefaultValuesDto() =
    takeIf { it.isNotEmpty() }
        ?.entries?.associate { (locale, defaults) ->
            locale.toLanguageTag() to defaults.values.sortedBy { it.order }.map { it.value }
        }?.let {
            StringArrayDefaultValuesDto(it)
        }
