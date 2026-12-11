package com.lmalecic.iis.dto.contenttype.validations

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.dto.contenttype.rule.EnabledMarksRuleDto
import com.lmalecic.iis.dto.contenttype.rule.EnabledNodeTypesRuleDto
import com.lmalecic.iis.dto.contenttype.rule.RichTextNodesRuleDto
import com.lmalecic.iis.dto.contenttype.rule.SizeRuleDto
import jakarta.xml.bind.annotation.XmlAccessType
import jakarta.xml.bind.annotation.XmlAccessorType

@JsonInclude(JsonInclude.Include.NON_NULL)
@XmlAccessorType(XmlAccessType.FIELD)
data class RichTextValidationsDto(
    var size: SizeRuleDto? = null,
    var enabledMarks: EnabledMarksRuleDto? = null,
    var enabledNodeTypes: EnabledNodeTypesRuleDto? = null,
    var nodes: RichTextNodesRuleDto? = null,
)