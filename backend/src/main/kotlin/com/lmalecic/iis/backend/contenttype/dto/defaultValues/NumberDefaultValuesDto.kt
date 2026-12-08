package com.lmalecic.iis.backend.contenttype.dto.defaultValues

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import java.math.BigDecimal

@XmlAccessorType(XmlAccessType.FIELD)
class NumberDefaultValuesDto(
    @XmlElement(name = "value")
    var entries: MutableList<LocalizedDefaultEntry> = mutableListOf()
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(values: Map<String, BigDecimal>) : this(
        values.map { (locale, value) ->
            LocalizedDefaultEntry(locale, value.toPlainString())
        }.toMutableList()
    )

    @JsonValue
    fun asMap(): Map<String, BigDecimal> = entries.associate { it.locale to it.text.trim().toBigDecimal() }
}