package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.dto.IntegerDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToString
import java.util.Locale

fun MutableMap<Locale, Long>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { IntegerDefaultValuesDto(it.mapKeysToString()) }
