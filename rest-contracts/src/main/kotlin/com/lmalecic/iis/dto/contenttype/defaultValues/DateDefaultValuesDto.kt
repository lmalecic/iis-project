package com.lmalecic.iis.dto.contenttype.defaultValues

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@XmlAccessorType(XmlAccessType.FIELD)
class DateDefaultValuesDto(
    @XmlElement(name = "value")
    var entries: MutableList<LocalizedDefaultEntry> = mutableListOf()
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(values: Map<String, OffsetDateTime>) : this(
        values.map { (locale, value) ->
            LocalizedDefaultEntry(
                locale,
                value.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
            )
        }.toMutableList()
    )

    @JsonValue
    fun asMap(): Map<String, OffsetDateTime> = entries.associate { it.locale to OffsetDateTime.parse(it.text.trim()) }
}