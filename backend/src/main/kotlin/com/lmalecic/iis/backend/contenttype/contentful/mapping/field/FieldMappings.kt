package com.lmalecic.iis.backend.contenttype.contentful.mapping.field

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulAssetArrayFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulAssetFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulBooleanFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulDateFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulDecimalFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulEntryArrayFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulEntryFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulIntegerFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulLocationFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulObjectFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulRichTextFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulSymbolArrayFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulSymbolFieldDto
import com.lmalecic.iis.backend.contenttype.contentful.ContentfulTextFieldDto

fun ContentfulFieldDto.toDto() = when (this) {
    is ContentfulAssetArrayFieldDto -> this.toDto()
    is ContentfulEntryArrayFieldDto -> this.toDto()
    is ContentfulSymbolArrayFieldDto -> this.toDto()
    is ContentfulBooleanFieldDto -> this.toDto()
    is ContentfulDateFieldDto -> this.toDto()
    is ContentfulDecimalFieldDto -> this.toDto()
    is ContentfulIntegerFieldDto -> this.toDto()
    is ContentfulSymbolFieldDto -> this.toDto()
    is ContentfulTextFieldDto -> this.toDto()
    is ContentfulAssetFieldDto -> this.toDto()
    is ContentfulEntryFieldDto -> this.toDto()
    is ContentfulLocationFieldDto -> this.toDto()
    is ContentfulObjectFieldDto -> this.toDto()
    is ContentfulRichTextFieldDto -> this.toDto()
}