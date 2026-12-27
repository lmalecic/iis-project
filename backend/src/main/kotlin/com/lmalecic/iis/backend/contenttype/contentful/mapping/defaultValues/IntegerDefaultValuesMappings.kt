package com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.IntegerDefaultValuesDto

fun Map<String, Long?>.toIntegerDefaultValuesDto() = this.mapDefaultValues(::IntegerDefaultValuesDto)