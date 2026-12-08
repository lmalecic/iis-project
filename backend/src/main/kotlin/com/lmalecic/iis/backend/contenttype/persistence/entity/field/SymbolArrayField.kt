package com.lmalecic.iis.backend.contenttype.persistence.entity.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.localeDefaults.SymbolArrayLocaleDefaults
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.SymbolArrayItemValidations
import jakarta.persistence.CascadeType
import jakarta.persistence.Embedded
import jakarta.persistence.Entity
import jakarta.persistence.MapKey
import jakarta.persistence.OneToMany
import java.util.Locale

@Entity
class SymbolArrayField(
    contentType: ContentType,
    identifier: String,
    name: String,
) : ArrayField(contentType, identifier, name) {
    @Embedded
    var itemValidations: SymbolArrayItemValidations? = null

    @OneToMany(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    @MapKey(name = "locale")
    var defaultValuesByLocale: MutableMap<Locale, SymbolArrayLocaleDefaults> = linkedMapOf()
}
