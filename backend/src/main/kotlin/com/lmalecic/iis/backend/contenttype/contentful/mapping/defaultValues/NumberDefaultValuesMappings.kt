package com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.NumberDefaultValuesDto
import java.math.BigDecimal

fun Map<String, BigDecimal?>.toNumberDefaultValuesDto() = this.mapDefaultValues(::NumberDefaultValuesDto)