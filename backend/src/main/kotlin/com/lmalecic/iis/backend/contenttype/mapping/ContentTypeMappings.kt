package com.lmalecic.iis.backend.contenttype.mapping

import com.lmalecic.iis.backend.contenttype.dto.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.mapping.field.toDto
import com.lmalecic.iis.backend.contenttype.mapping.field.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field

fun ContentType.toDto() = ContentTypeDto(
    id = this.id,
    name = this.name,
    description = this.description,
    displayField = this.displayField?.identifier,
    fields = this.fields.mapTo(mutableListOf(), Field::toDto)
)

fun ContentTypeDto.toEntity(): ContentType {
    val contentType = ContentType(
        id = this.id,
        name = this.name,
        description = this.description,
    )

    this.fields.forEach { fieldDto ->
        val field = fieldDto.toEntity(contentType)
        contentType.fields.add(field)

        if (field.identifier == this.displayField) {
            contentType.displayField = field
        }
    }

    require(this.displayField == null || contentType.displayField != null) {
        "Invalid display field on content type '${this.id}'; field '${this.displayField}' does not exist in the content type."
    }

    return contentType
}