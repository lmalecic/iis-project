package com.lmalecic.iis.backend.contenttype.persistence.entity.validations

import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.DateRangeRule
import jakarta.persistence.CascadeType
import jakarta.persistence.Embeddable
import jakarta.persistence.OneToOne

@Embeddable
class DateValidations(
    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var dateRange: DateRangeRule? = null,
)