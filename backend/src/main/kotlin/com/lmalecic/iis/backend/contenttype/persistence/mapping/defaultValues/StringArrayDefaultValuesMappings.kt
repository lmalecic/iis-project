package com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.StringArrayDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLocale
import com.lmalecic.iis.backend.contenttype.persistence.entity.defaultValue.SymbolArrayDefaultValue
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.localeDefaults.SymbolArrayLocaleDefaults
import com.lmalecic.iis.backend.contenttype.persistence.mapping.mapKeysToLocale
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

fun MutableMap<Locale, SymbolArrayLocaleDefaults>.applyDto(dto: StringArrayDefaultValuesDto?, field: SymbolArrayField) = apply {
    val incomingDefaults = dto?.asMap()
        ?.mapKeysToLocale()
        .orEmpty()

    this.keys.retainAll(incomingDefaults.keys)

    incomingDefaults.forEach { (locale, values) ->
        val localeDefaults = this.getOrPut(locale) {
            SymbolArrayLocaleDefaults(
                field = field,
                locale = locale
            )
        }

        localeDefaults.applyDto(values)
    }
}

fun SymbolArrayLocaleDefaults.applyDto(values: List<String>) = apply {
    values.forEachIndexed { index, value ->
        val existing = this.values.getOrNull(index)

        if (existing != null) {
            existing.value = value
        } else {
            this.values.add(
                SymbolArrayDefaultValue(
                    localeDefaults = this,
                    value = value
                )
            )
        }
    }

    while (this.values.size > values.size) {
        this.values.removeAt(this.values.lastIndex)
    }
}