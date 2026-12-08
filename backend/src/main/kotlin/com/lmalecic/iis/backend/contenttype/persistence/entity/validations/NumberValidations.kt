package com.lmalecic.iis.backend.contenttype.persistence.entity.validations

import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.NumberAllowedValuesRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RangeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.UniqueRule
import jakarta.persistence.CascadeType
import jakarta.persistence.Embeddable
import jakarta.persistence.OneToOne

@Embeddable
class NumberValidations(
    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var unique: UniqueRule? = null,

    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var range: RangeRule? = null,

    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var allowedValues: NumberAllowedValuesRule? = null
)