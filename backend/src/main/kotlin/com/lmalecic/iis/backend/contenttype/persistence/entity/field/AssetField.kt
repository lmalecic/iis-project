package com.lmalecic.iis.backend.contenttype.persistence.entity.field

import com.lmalecic.iis.backend.contenttype.persistence.entity.ContentType
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetFileSizeRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.AssetImageDimensionsRule
import com.lmalecic.iis.backend.contenttype.persistence.entity.rule.LinkMimetypeGroupRule
import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.OneToOne

@Entity
class AssetField(
    contentType: ContentType,
    identifier: String,
    name: String
) : Field(contentType, identifier, name) {
    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var fileSizeRule: AssetFileSizeRule? = null

    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var imageDimensionsRule: AssetImageDimensionsRule? = null

    @OneToOne(
        mappedBy = "field",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    var linkMimetypeGroupRule: LinkMimetypeGroupRule? = null
}
