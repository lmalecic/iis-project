package com.lmalecic.iis.backend.contenttype.contentful.mapping.rule

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.exception.requireValidContentType
import com.lmalecic.iis.backend.contenttype.exception.requireValidContentTypeNotNull
import com.lmalecic.iis.dto.contenttype.rule.RichTextAssetNodeRestrictionDto
import com.lmalecic.iis.dto.contenttype.rule.RichTextEntryNodeRestrictionDto
import com.lmalecic.iis.dto.contenttype.rule.RichTextNodesRuleDto

fun ContentfulValidationDto.NodesRule.toDto() = RichTextNodesRuleDto(
    embeddedEntryBlock = this.nodes.embeddedEntryBlock?.toEntryNodeRestrictionDto(),
    embeddedEntryInline = this.nodes.embeddedEntryInline?.toEntryNodeRestrictionDto(),
    entryHyperlink = this.nodes.entryHyperlink?.toEntryNodeRestrictionDto(),
    embeddedAssetBlock = this.nodes.embeddedAssetBlock?.toAssetNodeRestrictionDto(),
    assetHyperlink = this.nodes.assetHyperlink?.toAssetNodeRestrictionDto(),
)

private fun List<ContentfulValidationDto.RichTextEntry>.toEntryNodeRestrictionDto(): RichTextEntryNodeRestrictionDto {
    val restriction = RichTextEntryNodeRestrictionDto()

    this.forEach { rule ->
        when (rule) {
            is ContentfulValidationDto.SizeRule -> {
                requireValidContentType(restriction.size == null) { "Duplicate Rich Text Entry Size Rule." }
                restriction.size = rule.toDto()
            }

            is ContentfulValidationDto.LinkContentTypeRule -> {
                requireValidContentType(restriction.linkContentType == null) { "Duplicate Rich Text Entry Content Type Rule." }
                restriction.linkContentType = rule.toDto()
            }
        }
    }

    return restriction
}

private fun List<ContentfulValidationDto.Size>.toAssetNodeRestrictionDto(): RichTextAssetNodeRestrictionDto {
    val rule = requireValidContentTypeNotNull(this.singleOrNull()) { "An asset node restriction requires exactly one size rule." }

    return when (rule) {
        is ContentfulValidationDto.SizeRule -> RichTextAssetNodeRestrictionDto(size = rule.toDto())
    }
}