package com.lmalecic.iis.backend.contenttype.persistence.entity.localeDefaults

import com.lmalecic.iis.backend.contenttype.persistence.converter.LocaleTagConverter
import com.lmalecic.iis.backend.contenttype.persistence.entity.defaultValue.SymbolArrayDefaultValue
import com.lmalecic.iis.backend.contenttype.persistence.entity.field.SymbolArrayField
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Convert
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.OrderColumn
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.util.Locale

@Entity
@Table(
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["field_id", "locale"]),
    ]
)
class SymbolArrayLocaleDefaults(
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(nullable = false)
    var field: SymbolArrayField,

    @Column(nullable = false)
    @Convert(converter = LocaleTagConverter::class)
    var locale: Locale,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        protected set

    @OneToMany(
        mappedBy = "localeDefaults",
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
    )
    @OrderColumn(name = "position")
    var values: MutableList<SymbolArrayDefaultValue> = mutableListOf()
}