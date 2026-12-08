package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.ArrayValidationsDto
import com.lmalecic.iis.backend.contenttype.dto.RegexRuleDto
import com.lmalecic.iis.backend.contenttype.dto.SizeRuleDto
import com.lmalecic.iis.backend.contenttype.dto.StringAllowedValuesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.StringArrayDefaultValuesDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType
import jakarta.xml.bind.annotation.XmlRootElement
import jakarta.xml.bind.annotation.XmlType

@JsonTypeName("symbolArray")
@XmlRootElement(name = "symbolArrayField")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = ["defaultValues", "validations", "itemValidations"])
class SymbolArrayFieldDto(
    id: String = "",
    name: String = "",
    required: Boolean = false,
    localized: Boolean = false,
    disabled: Boolean = false,
    omitted: Boolean = false,
    var defaultValues: StringArrayDefaultValuesDto? = null,
    var validations: ArrayValidationsDto? = null,
    var itemValidations: SymbolArrayItemValidationsDto? = null,
) : FieldDto(id, name, required, localized, disabled, omitted)

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class SymbolArrayItemValidationsDto(
    var size: SizeRuleDto? = null,
    var allowedValues: StringAllowedValuesRuleDto? = null,
    var regex: RegexRuleDto? = null,
    var prohibitRegex: RegexRuleDto? = null,
)
