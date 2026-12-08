package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.RegexRuleDto
import com.lmalecic.iis.backend.contenttype.dto.SizeRuleDto
import com.lmalecic.iis.backend.contenttype.dto.StringAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.StringDefaultValuesDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("text")
@XmlRootElement(name = "textField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["defaultValues", "validations"])
class TextFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var defaultValues: StringDefaultValuesDto? = null,
    var validations: TextValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class TextValidationsDto(
    var regex: RegexRuleDto? = null,
    var prohibitRegexRule: RegexRuleDto? = null,
    var size: SizeRuleDto? = null,
    var allowedValues: StringAllowedValuesRuleDto? = null
)
