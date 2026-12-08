package com.lmalecic.iis.backend.contenttype.persistence.entity.validations

import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.ProhibitRegexRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.RegexRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.SizeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.SymbolAllowedValuesRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.UniqueRule
import jakarta.persistence.CascadeType
import jakarta.persistence.Embeddable
import jakarta.persistence.OneToOne

@Embeddable
class SymbolValidations(
    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var size: SizeRule? = null,

    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var allowedValues: SymbolAllowedValuesRule? = null,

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
    var regex: RegexRule? = null,

    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var prohibitRegex: ProhibitRegexRule? = null
)