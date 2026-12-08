package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.validations.RichTextValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("richText")
@XmlRootElement(name = "richTextField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["validations"])
class RichTextFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var validations: RichTextValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
