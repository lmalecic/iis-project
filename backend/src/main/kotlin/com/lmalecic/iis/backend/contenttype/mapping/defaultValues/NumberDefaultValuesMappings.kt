package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.dto.defaultValues.NumberDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToString
import java.math.BigDecimal
import java.util.Locale

fun MutableMap<Locale, BigDecimal>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { NumberDefaultValuesDto(it.mapKeysToString()) }
