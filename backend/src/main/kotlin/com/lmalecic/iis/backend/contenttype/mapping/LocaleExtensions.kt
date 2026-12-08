package com.lmalecic.iis.backend.contenttype.mapping

import java.util.Locale

fun <T> MutableMap<Locale, T>.mapKeysToString() = this.mapKeys {
    it.key.toLanguageTag()
}