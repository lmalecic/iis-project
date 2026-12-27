package com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues

import com.lmalecic.iis.backend.contenttype.contentful.mapping.toOffsetDateTime
import com.lmalecic.iis.dto.contenttype.defaultValues.DateDefaultValuesDto

fun Map<String, String?>.toDateDefaultValuesDto() = this.mapDefaultValues { values ->
    DateDefaultValuesDto(
        values.mapValues { (_, value) -> value.toOffsetDateTime() }
    )
}