package com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.StringDefaultValuesDto

fun Map<String, String?>.toStringDefaultValuesDto() = this.mapDefaultValues(::StringDefaultValuesDto)