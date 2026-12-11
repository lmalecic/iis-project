package com.lmalecic.iis.dto.contenttype.field

import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.dto.contenttype.validations.EntryValidationsDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement

@JsonTypeName("entry")
@XmlRootElement(name = "entryField")
@XmlAccessorType(XmlAccessType.FIELD)
class EntryFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var validations: EntryValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)
