package com.lmalecic.iis.backend.contenttype.persistence.mapping.defaultValues

import java.util.Locale

fun <T> MutableMap<Locale, T>.applyDto(values: Map<Locale, T>) = apply {
    this.keys.retainAll(values.keys)
    this.putAll(values)
}