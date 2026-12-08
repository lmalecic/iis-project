package com.lmalecic.iis.backend.contenttype.persistence.entity.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.EntryValidations
import jakarta.persistence.Embedded
import jakarta.persistence.Entity

@Entity
class EntryArrayField(
    contentType: ContentType,
    identifier: String,
    name: String,
) : ArrayField(contentType, identifier, name) {
    @Embedded
    var itemValidations: EntryValidations? = null
}
