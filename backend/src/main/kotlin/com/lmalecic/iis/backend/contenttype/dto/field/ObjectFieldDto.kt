package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.validations.ObjectValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement

@JsonTypeName("object")
@XmlRootElement(name = "objectField")
@XmlAccessorType(XmlAccessType.FIELD)
class ObjectFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var validations: ObjectValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
