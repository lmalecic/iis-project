package com.lmalecic.iis.backend.contenttype.dto.validations

import com.fasterxml.jackson.annotation.JsonInclude
import com.lmalecic.iis.backend.contenttype.dto.rule.EnabledMarksRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.EnabledNodeTypesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.RichTextNodesRuleDto
import com.lmalecic.iis.backend.contenttype.dto.rule.SizeRuleDto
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