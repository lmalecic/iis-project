package com.lmalecic.iis.backend.contenttype.mapping

import com.lmalecic.iis.backend.contenttype.dto.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.mapping.field.toDto
import com.lmalecic.iis.backend.contenttype.mapping.field.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import kotlin.collections.forEachIndexed

fun ContentType.toDto(): ContentTypeDto = ContentTypeDto(
    id = this.id,
    name = this.name,
    description = this.description,
    displayField = this.displayField?.identifier,
    fields = this.fields.values.mapTo(mutableListOf(), Field::toDto)
)

fun ContentTypeDto.toEntity(): ContentType {
    val contentType = ContentType(
        id = this.id,
        name = this.name,
        description = this.description,
    )

    this.fields.forEachIndexed { index, fieldDto ->
        val field = fieldDto.toEntity(contentType, index)
        contentType.fields[field.identifier] = field
    }

    contentType.displayField = displayField?.let { identifier ->
        requireNotNull(contentType.fields[identifier]) {
            "Invalid display field on content type '$id'; field '$identifier' does not exist in the content type."
        }
    }

    return contentType
}