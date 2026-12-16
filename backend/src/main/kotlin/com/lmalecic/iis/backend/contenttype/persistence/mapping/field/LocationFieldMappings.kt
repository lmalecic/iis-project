package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.dto.contenttype.field.LocationFieldDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.LocationField

fun LocationField.toDto() = LocationFieldDto(
    id = this.identifier,
    name = this.name,
    required = this.required,
    localized = this.localized,
    disabled = this.disabled,
    omitted = this.omitted,
)

fun LocationFieldDto.toEntity(contentType: ContentType) = LocationField(
    contentType = contentType,
    identifier = this.id,
    name = this.name,
).applyFieldProperties(this)

fun LocationField.applyDto(dto: LocationFieldDto) = applyFieldUpdate(dto)