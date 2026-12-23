package com.lmalecic.iis.client.contenttype

import com.lmalecic.iis.dto.contenttype.field.FieldDto
import com.lmalecic.iis.dto.contenttype.field.AssetFieldDto
import com.lmalecic.iis.dto.contenttype.field.AssetArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.BooleanFieldDto
import com.lmalecic.iis.dto.contenttype.field.DateFieldDto
import com.lmalecic.iis.dto.contenttype.field.EntryFieldDto
import com.lmalecic.iis.dto.contenttype.field.EntryArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.IntegerFieldDto
import com.lmalecic.iis.dto.contenttype.field.LocationFieldDto
import com.lmalecic.iis.dto.contenttype.field.NumberFieldDto
import com.lmalecic.iis.dto.contenttype.field.ObjectFieldDto
import com.lmalecic.iis.dto.contenttype.field.RichTextFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolFieldDto
import com.lmalecic.iis.dto.contenttype.field.SymbolArrayFieldDto
import com.lmalecic.iis.dto.contenttype.field.TextFieldDto

internal val FieldDto.effectiveId: String get() = newId ?: id

/** Updates the shared properties while retaining the concrete field's defaults and validations. */
internal fun FieldDto.withDetails(
    id: String = this.id,
    name: String = this.name,
    required: Boolean = this.required,
    localized: Boolean = this.localized,
    disabled: Boolean = this.disabled,
    omitted: Boolean = this.omitted,
): FieldDto = when (this) {
    is AssetArrayFieldDto -> AssetArrayFieldDto(
        id, name, required, localized, disabled, omitted, validations, itemValidations,
    )
    is AssetFieldDto -> AssetFieldDto(id, name, required, localized, disabled, omitted, validations)
    is BooleanFieldDto -> BooleanFieldDto(id, name, required, localized, disabled, omitted, defaultValues)
    is DateFieldDto -> DateFieldDto(id, name, required, localized, disabled, omitted, defaultValues, validations)
    is EntryArrayFieldDto -> EntryArrayFieldDto(
        id, name, required, localized, disabled, omitted, validations, itemValidations,
    )
    is EntryFieldDto -> EntryFieldDto(id, name, required, localized, disabled, omitted, validations)
    is IntegerFieldDto -> IntegerFieldDto(id, name, required, localized, disabled, omitted, defaultValues, validations)
    is LocationFieldDto -> LocationFieldDto(id, name, required, localized, disabled, omitted)
    is NumberFieldDto -> NumberFieldDto(id, name, required, localized, disabled, omitted, defaultValues, validations)
    is ObjectFieldDto -> ObjectFieldDto(id, name, required, localized, disabled, omitted, validations)
    is RichTextFieldDto -> RichTextFieldDto(id, name, required, localized, disabled, omitted, validations)
    is SymbolArrayFieldDto -> SymbolArrayFieldDto(
        id, name, required, localized, disabled, omitted, defaultValues, validations, itemValidations,
    )
    is SymbolFieldDto -> SymbolFieldDto(id, name, required, localized, disabled, omitted, defaultValues, validations)
    is TextFieldDto -> TextFieldDto(id, name, required, localized, disabled, omitted, defaultValues, validations)
}.also { it.newId = newId }
