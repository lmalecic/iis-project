package com.lmalecic.iis.backend.contenttype.mapping.field

import com.lmalecic.iis.backend.contenttype.dto.field.AssetArrayFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.AssetFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.BooleanFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.DateFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.EntryArrayFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.EntryFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.FieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.IntegerFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.LocationFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.NumberFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.ObjectFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.RichTextFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.SymbolArrayFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.SymbolFieldDto
import com.lmalecic.iis.backend.contenttype.dto.field.TextFieldDto
import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.AssetArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.AssetField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.BooleanField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.DateField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.EntryArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.EntryField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.Field
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.IntegerField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.LocationField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.NumberField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.ObjectField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.RichTextField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolField
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.TextField

fun <T : Field, R : FieldDto> T.applyFieldProperties(dto: R) = this.apply {
    required = dto.required
    localized = dto.localized
    disabled = dto.disabled
    omitted = dto.omitted
}

fun Field.toDto(): FieldDto = when (this) {
    is SymbolField -> toDto()
    is TextField -> toDto()
    is RichTextField -> toDto()
    is IntegerField -> toDto()
    is NumberField -> toDto()
    is DateField -> toDto()
    is LocationField -> toDto()
    is BooleanField -> toDto()
    is ObjectField -> toDto()
    is EntryField -> toDto()
    is AssetField -> toDto()
    is SymbolArrayField -> toDto()
    is EntryArrayField -> toDto()
    is AssetArrayField -> toDto()
    else -> error("Unsupported field type: ${this.javaClass.name}")
}

fun FieldDto.toEntity(contentType: ContentType): Field = when (this) {
    is SymbolFieldDto -> toEntity(contentType)
    is TextFieldDto -> toEntity(contentType)
    is RichTextFieldDto -> toEntity(contentType)
    is IntegerFieldDto -> toEntity(contentType)
    is NumberFieldDto -> toEntity(contentType)
    is DateFieldDto -> toEntity(contentType)
    is LocationFieldDto -> toEntity(contentType)
    is BooleanFieldDto -> toEntity(contentType)
    is ObjectFieldDto -> toEntity(contentType)
    is EntryFieldDto -> toEntity(contentType)
    is AssetFieldDto -> toEntity(contentType)
    is SymbolArrayFieldDto -> toEntity(contentType)
    is EntryArrayFieldDto -> toEntity(contentType)
    is AssetArrayFieldDto -> toEntity(contentType)
}
