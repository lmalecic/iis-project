package com.lmalecic.iis.backend.contenttype.persistence.entity.validations

import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.ArraySizeRule
import jakarta.persistence.CascadeType
import jakarta.persistence.Embeddable
import jakarta.persistence.OneToOne

@Embeddable
class ArrayValidations(
    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var size: ArraySizeRule? = null,
)