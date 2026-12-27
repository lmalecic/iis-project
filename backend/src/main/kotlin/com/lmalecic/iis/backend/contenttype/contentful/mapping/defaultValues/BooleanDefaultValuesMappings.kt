package com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.BooleanDefaultValuesDto

fun Map<String, Boolean?>.toBooleanDefaultValuesDto() = this.mapDefaultValues(::BooleanDefaultValuesDto)