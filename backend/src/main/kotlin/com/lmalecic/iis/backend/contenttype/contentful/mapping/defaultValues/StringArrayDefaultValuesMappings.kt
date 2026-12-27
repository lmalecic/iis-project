package com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues

import com.lmalecic.iis.dto.contenttype.defaultValues.StringArrayDefaultValuesDto

fun Map<String, List<String>?>.toStringArrayDefaultValuesDto() = this.mapDefaultValues(::StringArrayDefaultValuesDto)