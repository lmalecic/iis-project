package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.dto.defaultValues.StringArrayDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToLocale
import com.lmalecic.iis.backend.contenttype.persistence.entity.defaultValue.SymbolArrayDefaultValue
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.localeDefaults.SymbolArrayLocaleDefaults
import java.util.Locale

fun MutableMap<Locale, SymbolArrayLocaleDefaults>.toDefaultValuesDto() =
    takeIf { it.isNotEmpty() }
        ?.entries?.associate { (locale, defaults) ->
            locale.toLanguageTag() to defaults.values.map { it.value }
        }?.let {
            StringArrayDefaultValuesDto(it)
        }

fun StringArrayDefaultValuesDto.toEntity(field: SymbolArrayField) = this.asMap()
    .mapKeysToLocale()
    .mapValues { (locale, defaultValues) ->
        SymbolArrayLocaleDefaults(
            field = field,
            locale = locale
        ).apply {
            defaultValues.forEach {
                this.values.add(
                    SymbolArrayDefaultValue(
                        localeDefaults = this,
                        value = it
                    )
                )
            }
        }
    }