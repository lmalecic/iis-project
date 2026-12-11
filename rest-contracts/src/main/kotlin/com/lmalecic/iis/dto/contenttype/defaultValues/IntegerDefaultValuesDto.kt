package com.lmalecic.iis.dto.contenttype.defaultValues

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement

@XmlAccessorType(XmlAccessType.FIELD)
class IntegerDefaultValuesDto(
    @XmlElement(name = "value")
    var entries: MutableList<LocalizedDefaultEntry> = mutableListOf()
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(values: Map<String, Long>) : this(
        values.map { (locale, value) ->
            LocalizedDefaultEntry(
                locale,
                value.toString()
            )
        }.toMutableList()
    )

    @JsonValue
    fun asMap(): Map<String, Long> = entries.associate { it.locale to it.text.trim().toLong() }
}