package com.lmalecic.iis.backend.contenttype.persistence.entity.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.ObjectValidations
import jakarta.persistence.Embedded
import jakarta.persistence.Entity

@Entity
class ObjectField(
    contentType: ContentType,
    identifier: String,
    name: String
) : Field(contentType, identifier, name) {
    @Embedded
    var validations: ObjectValidations? = null
}
