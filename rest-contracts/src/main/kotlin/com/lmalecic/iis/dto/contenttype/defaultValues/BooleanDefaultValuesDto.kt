package com.lmalecic.iis.dto.contenttype.defaultValues

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement

@XmlAccessorType(XmlAccessType.FIELD)
class BooleanDefaultValuesDto(
    @XmlElement(name = "value")
    var entries: MutableList<LocalizedDefaultEntry> = mutableListOf()
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(values: Map<String, Boolean>) : this(
        values.map { (locale, value) ->
            LocalizedDefaultEntry(
                locale,
                value.toString()
            )
        }.toMutableList()
    )

    @JsonValue
    fun asMap(): Map<String, Boolean> = entries.associate {
        it.locale to when (val text = it.text.trim()) {
            "true", "1" -> true
            "false", "0" -> false
            else -> throw IllegalArgumentException("Invalid boolean default '${text}' for locale '${it.locale}'")
        }
    }
}