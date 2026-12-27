package com.lmalecic.iis.backend.contenttype.contentful.mapping.defaultValues

internal inline fun <V : Any, T : Any> Map<String, V?>.mapDefaultValues(create: (Map<String, V>) -> T): T? {
    val values = this.mapNotNull { (locale, value) -> value?.let { locale to it } }
        .toMap()
    return if (values.isEmpty()) null else create(values)
}