package com.lmalecic.iis.backend.contenttype.persistence.entity.validations

import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetFileSizeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetImageDimensionsRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.LinkMimetypeGroupRule
import jakarta.persistence.CascadeType
import jakarta.persistence.Embeddable
import jakarta.persistence.OneToOne

@Embeddable
class AssetValidations(
    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var fileSize: AssetFileSizeRule? = null,

    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var imageDimensions: AssetImageDimensionsRule? = null,

    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var linkMimetypeGroup: LinkMimetypeGroupRule? = null,
)