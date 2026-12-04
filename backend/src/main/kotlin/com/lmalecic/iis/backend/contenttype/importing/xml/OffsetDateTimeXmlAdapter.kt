package com.lmalecic.iis.backend.contenttype.importing.xml

import jakarta.xml.bind.annotation.adapters.XmlAdapter
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

class OffsetDateTimeXmlAdapter : XmlAdapter<String, OffsetDateTime>() {
    private val formatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME

    override fun unmarshal(v: String?): OffsetDateTime? =
        v?.let { OffsetDateTime.parse(it.trim(), formatter) }

    override fun marshal(v: OffsetDateTime?): String? =
        v?.format(formatter)
}