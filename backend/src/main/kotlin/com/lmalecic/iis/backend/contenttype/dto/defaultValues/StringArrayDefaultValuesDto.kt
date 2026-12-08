package com.lmalecic.iis.backend.contenttype.dto.defaultValues

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement

@XmlAccessorType(XmlAccessType.FIELD)
class StringArrayDefaultValuesDto(
    @XmlElement(name = "value")
    var entries: MutableList<LocalizedDefaultEntry> = mutableListOf()
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(values: Map<String, List<String>>) : this(
        values.flatMap { (locale, defaults) ->
            defaults.map { value ->
                LocalizedDefaultEntry(locale, value)
            }
        }.toMutableList()
    )

    @JsonValue
    fun asMap(): Map<String, List<String>> = entries.groupBy({ it.locale }, { it.text })
}