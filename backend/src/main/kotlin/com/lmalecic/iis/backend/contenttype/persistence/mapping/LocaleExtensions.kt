package com.lmalecic.iis.backend.contenttype.persistence.mapping

import java.util.Locale

fun <M : Map<Locale, T>, T> M.mapKeysToLanguageTag() = this.mapKeys {
    it.key.toLanguageTag()
}

fun <M : Map<String, T>, T> M.mapKeysToLocale() = this.mapKeys {
    Locale.forLanguageTag(it.key)
}