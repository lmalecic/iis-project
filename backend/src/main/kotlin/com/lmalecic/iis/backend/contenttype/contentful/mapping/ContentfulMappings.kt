package com.lmalecic.iis.backend.contenttype.contentful.mapping

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulContentTypeDto
import com.lmalecic.iis.backend.contenttype.contentful.mapping.field.toDto
import com.lmalecic.iis.dto.contenttype.ContentTypeDto

fun ContentfulContentTypeDto.toDto() = ContentTypeDto(
    id = this.sys.id,
    name = this.name,
    description = this.description,
    displayField = this.displayField,
    fields = this.fields.mapTo(mutableListOf()) { it.toDto() }
)