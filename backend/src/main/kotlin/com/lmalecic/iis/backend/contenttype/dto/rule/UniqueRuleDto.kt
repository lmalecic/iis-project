package com.lmalecic.iis.backend.contenttype.dto.rule

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonValue
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import tools.jackson.databind.JsonNode

@XmlAccessorType(XmlAccessType.FIELD)
class UniqueRuleDto(
    var message: String? = null,
) {
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    constructor(value: JsonNode) : this(
        message = when {
            value.isBoolean && value.booleanValue() -> null
            value.isObject -> requireNotNull(
                value.get("message")?.takeIf { it.isString }
            ) {
                "A unique rule object must contain a message."
            }.asString()

            else -> throw IllegalArgumentException("Expected true or a unique rule object.")
        }
    )

    @JsonValue
    fun toJson(): Any = message?.let { mapOf("message" to it) } ?: true
}