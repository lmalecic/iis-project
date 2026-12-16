package com.lmalecic.iis.dto.contenttype.field

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonTypeInfo
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlAttribute
import jakarta.xml.bind.annotation.XmlElement
import jakarta.xml.bind.annotation.XmlTransient
import jakarta.xml.bind.annotation.XmlType

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["id", "name"])
sealed class FieldDto(
    @XmlElement(required = true)
    val id: String = "",

    @XmlElement(required = true)
    val name: String = "",

    @XmlAttribute
    val required: Boolean = false,

    @XmlAttribute
    val localized: Boolean = false,

    @XmlAttribute
    val disabled: Boolean = false,

    @XmlAttribute
    val omitted: Boolean = false,
) {
    @XmlTransient
    var newId: String? = null
}
