package com.lmalecic.iis.backend.contenttype.persistence.entity.defaultValue

import com.lmalecic.iis.backend.contenttype.persistence.entity.localeDefaults.SymbolArrayLocaleDefaults
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne

@Entity
class SymbolArrayDefaultValue(
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(nullable = false)
    var localeDefaults: SymbolArrayLocaleDefaults,

    @Column(name = "default_value", nullable = false, length = 256)
    var value: String,

    @Column(nullable = false)
    var order: Int,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        protected set
}
