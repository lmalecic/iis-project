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

fun FieldDto.toEntity(contentType: ContentType, order: Int): Field = when (this) {
    is SymbolFieldDto -> toEntity(contentType, order)
    is TextFieldDto -> toEntity(contentType, order)
    is RichTextFieldDto -> toEntity(contentType, order)
    is IntegerFieldDto -> toEntity(contentType, order)
    is NumberFieldDto -> toEntity(contentType, order)
    is DateFieldDto -> toEntity(contentType, order)
    is LocationFieldDto -> toEntity(contentType, order)
    is BooleanFieldDto -> toEntity(contentType, order)
    is ObjectFieldDto -> toEntity(contentType, order)
    is EntryFieldDto -> toEntity(contentType, order)
    is AssetFieldDto -> toEntity(contentType, order)
    is SymbolArrayFieldDto -> toEntity(contentType, order)
    is EntryArrayFieldDto -> toEntity(contentType, order)
    is AssetArrayFieldDto -> toEntity(contentType, order)
}
