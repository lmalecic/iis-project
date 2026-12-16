package com.lmalecic.iis.backend.contenttype.persistence.mapping

import com.lmalecic.iis.backend.contenttype.exception.requireValidContentType
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.toEntity
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.applyDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.toDto
import com.lmalecic.iis.backend.contenttype.persistence.mapping.field.toEntity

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

    requireValidContentType(this@toEntity.displayField == null || this.displayField != null) {
        "Invalid display field on content type '${this@toEntity.id}'; field '${this@toEntity.displayField}' does not exist in the content type."
    }
}

fun ContentType.applyDto(dto: ContentTypeDto) = apply {
    requireValidContentType(this.id == dto.id) { "Content Type id mismatch." }

    val existingFields = this.fields.associateBy { it.identifier }
    val incomingIds = mutableSetOf<String>()
    val resultingIds = mutableSetOf<String>()

    var displayFieldId = dto.displayField

    dto.fields.forEach { fieldDto ->
        val oldId = fieldDto.id
        val newId = fieldDto.newId ?: oldId

        requireValidContentType(incomingIds.add(oldId)) { "Duplicate field identifier '$oldId'." }
        requireValidContentType(resultingIds.add(newId)) { "Duplicate resulting field identifier '$newId'." }

        if (newId != oldId) {
            requireValidContentType(oldId in existingFields) { "Cannot rename nonexistent field '$oldId'." }
            requireValidContentType(newId !in existingFields) { "Cannot rename field '$oldId'; Field '$newId' already exists." }
        }

        if (dto.displayField == oldId) {
            displayFieldId = newId
        }
    }

    requireValidContentType(displayFieldId == null || displayFieldId in resultingIds) { "Display field '$displayFieldId' does not exist in the resulting Content Type." }

    this.name = dto.name
    this.description = dto.description

    val updatedFields = dto.fields.map { fieldDto ->
        existingFields[fieldDto.id]?.applyDto(fieldDto) ?: fieldDto.toEntity(this)
    }

    if (this.fields != updatedFields) {
        this.fields.clear()
        this.fields.addAll(updatedFields)
    }

    this.displayField = this.fields.find { it.identifier == displayFieldId }
}