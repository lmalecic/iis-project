package com.lmalecic.iis.dto.contenttype.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.dto.contenttype.validations.RichTextValidationsDto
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
