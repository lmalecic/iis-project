package com.lmalecic.iis.backend.contenttype.contentful.mapping

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneOffset

internal fun String.toOffsetDateTime(): OffsetDateTime = if (this.length == 10) {
    LocalDate.parse(this)
        .atStartOfDay()
        .atOffset(ZoneOffset.UTC)
} else {
    OffsetDateTime.parse(this)
}