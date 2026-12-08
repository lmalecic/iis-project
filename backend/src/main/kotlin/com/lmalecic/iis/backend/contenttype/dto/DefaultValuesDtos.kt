package com.lmalecic.iis.backend.contenttype.dto

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlAttribute
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlValue
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@XmlAccessorType(XmlAccessType.FIELD)
data class LocalizedDefaultEntry(
    @XmlAttribute(required = true)
    var locale: String = "",
    @XmlValue
    var text: String = ""
)

@XmlAccessorType(XmlAccessType.FIELD)
class StringDefaultValuesDto(
    @XmlElement(name = "value")
    var entries: MutableList<LocalizedDefaultEntry> = mutableListOf()
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(values: Map<String, String>) : this(
        values.map { (locale, value) ->
            LocalizedDefaultEntry(locale, value)
        }.toMutableList()
    )

    @JsonValue
    fun asMap(): Map<String, String> = entries.associate { it.locale to it.text }
}

@XmlAccessorType(XmlAccessType.FIELD)
class IntegerDefaultValuesDto(
    @XmlElement(name = "value")
    var entries: MutableList<LocalizedDefaultEntry> = mutableListOf()
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(values: Map<String, Long>) : this(
        values.map { (locale, value) ->
            LocalizedDefaultEntry(locale, value.toString())
        }.toMutableList()
    )

    @JsonValue
    fun asMap(): Map<String, Long> = entries.associate { it.locale to it.text.trim().toLong() }
}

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

@XmlAccessorType(XmlAccessType.FIELD)
class DateDefaultValuesDto(
    @XmlElement(name = "value")
    var entries: MutableList<LocalizedDefaultEntry> = mutableListOf()
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(values: Map<String, OffsetDateTime>) : this(
        values.map { (locale, value) ->
            LocalizedDefaultEntry(locale, value.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
        }.toMutableList()
    )

    @JsonValue
    fun asMap(): Map<String, OffsetDateTime> = entries.associate { it.locale to OffsetDateTime.parse(it.text.trim()) }
}

@XmlAccessorType(XmlAccessType.FIELD)
class BooleanDefaultValuesDto(
    @XmlElement(name = "value")
    var entries: MutableList<LocalizedDefaultEntry> = mutableListOf()
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(values: Map<String, Boolean>) : this(
        values.map { (locale, value) ->
            LocalizedDefaultEntry(locale, value.toString())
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