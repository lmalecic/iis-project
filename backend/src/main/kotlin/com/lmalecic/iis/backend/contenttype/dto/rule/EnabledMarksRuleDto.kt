package com.lmalecic.iis.backend.contenttype.dto.rule

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.backend.contenttype.Mark
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["message", "marks"])
data class EnabledMarksRuleDto(
    @XmlElement(name = "mark")
    var marks: MutableSet<Mark> = mutableSetOf(),
    var message: String? = null,
)