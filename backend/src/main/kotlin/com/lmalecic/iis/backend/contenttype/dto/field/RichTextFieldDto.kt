package com.lmalecic.iis.backend.contenttype.dto.field

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonTypeName
import com.lmalecic.iis.backend.contenttype.dto.EnabledMarksRuleDto
import com.lmalecic.iis.backend.contenttype.dto.EnabledNodeTypesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.RichTextNodesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.SizeRuleDto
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

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class RichTextValidationsDto(
    var size: SizeRuleDto? = null,
    var enabledMarks: EnabledMarksRuleDto? = null,
    var enabledNodeTypes: EnabledNodeTypesRuleDto? = null,
    var nodes: RichTextNodesRuleDto? = null,
)
