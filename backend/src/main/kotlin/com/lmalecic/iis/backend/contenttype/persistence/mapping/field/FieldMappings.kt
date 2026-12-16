package com.lmalecic.iis.backend.contenttype.persistence.mapping.field

import com.lmalecic.iis.backend.contenttype.exception.requireValidContentType
import com.lmalecic.iis.dto.contenttype.field.AssetArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.AssetFieldDto
import com.lmalecic.iis.dto.contenttype.field.BooleanFieldDto
import com.lmalecic.iis.dto.contenttype.field.DateFieldDto
import com.lmalecic.iis.dto.contenttype.field.EntryArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.EntryFieldDto
import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.dto.contenttype.field.IntegerFieldDto
import com.lmalecic.iis.dto.contenttype.field.LocationFieldDto
import com.lmalecic.iis.dto.contenttype.field.NumberFieldDto
import com.lmalecic.iis.dto.contenttype.field.ObjectFieldDto
import com.lmalecic.iis.dto.contenttype.field.RichTextFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import com.lmalecic.iis.dto.contenttype.field.TextFieldDto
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

fun <T : Field> T.applyFieldProperties(dto: FieldDto) = apply {
    required = dto.required
    localized = dto.localized
    disabled = dto.disabled
    omitted = dto.omitted
}

fun <T : Field> T.applyFieldUpdate(dto: FieldDto) = apply {
    requireValidContentType(this.identifier == dto.id) { "Field identifier mismatch." }

    this.identifier = dto.newId ?: dto.id
    this.name = dto.name

    this.applyFieldProperties(dto)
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

fun Field.applyDto(dto: FieldDto): Field = when (dto) {
    is AssetArrayFieldDto -> requireType<AssetArrayField>().applyDto(dto)
    is AssetFieldDto -> requireType<AssetField>().applyDto(dto)
    is BooleanFieldDto -> requireType<BooleanField>().applyDto(dto)
    is DateFieldDto -> requireType<DateField>().applyDto(dto)
    is EntryArrayFieldDto -> requireType<EntryArrayField>().applyDto(dto)
    is EntryFieldDto -> requireType<EntryField>().applyDto(dto)
    is IntegerFieldDto -> requireType<IntegerField>().applyDto(dto)
    is LocationFieldDto -> requireType<LocationField>().applyDto(dto)
    is NumberFieldDto -> requireType<NumberField>().applyDto(dto)
    is ObjectFieldDto -> requireType<ObjectField>().applyDto(dto)
    is RichTextFieldDto -> requireType<RichTextField>().applyDto(dto)
    is SymbolArrayFieldDto -> requireType<SymbolArrayField>().applyDto(dto)
    is SymbolFieldDto -> requireType<SymbolField>().applyDto(dto)
    is TextFieldDto -> requireType<TextField>().applyDto(dto)
}

private inline fun <reified Peak : Field> Field.requireType(): Peak {
    requireValidContentType(this is Peak) { "Cannot change the type of field '${this.identifier}'" }
    return this
}