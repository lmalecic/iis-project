package com.lmalecic.iis.backend.contenttype.persistence.entity.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.validations.AssetValidations
import jakarta.persistence.Embedded
import jakarta.persistence.Entity

@Entity
class AssetArrayField(
    contentType: ContentType,
    identifier: String,
    name: String,
    @Embedded
    var itemValidations: AssetValidations? = null
) : ArrayField(contentType, identifier, name)
