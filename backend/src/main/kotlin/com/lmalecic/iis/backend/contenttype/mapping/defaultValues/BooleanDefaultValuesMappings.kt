package com.lmalecic.iis.backend.contenttype.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.dto.BooleanDefaultValuesDto
import com.lmalecic.iis.backend.contenttype.mapping.mapKeysToString
import java.util.Locale

fun MutableMap<Locale, Boolean>.toDefaultValuesDto() = takeIf { it.isNotEmpty() }
    ?.let { BooleanDefaultValuesDto(it.mapKeysToString()) }
