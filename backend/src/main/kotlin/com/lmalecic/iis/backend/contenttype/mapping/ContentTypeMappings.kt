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

fun ContentTypeDto.toEntity() = ContentType(
    id = this.id,
    name = this.name,
    description = this.description,
).apply {
    this@toEntity.fields.forEach { fieldDto ->
        val field = fieldDto.toEntity(this)
        this.fields.add(field)

        if (field.identifier == this@toEntity.displayField) {
            this.displayField = field
        }
    }

    require(this@toEntity.displayField == null || this.displayField != null) {
        "Invalid display field on content type '${this@toEntity.id}'; field '${this@toEntity.displayField}' does not exist in the content type."
    }
}
