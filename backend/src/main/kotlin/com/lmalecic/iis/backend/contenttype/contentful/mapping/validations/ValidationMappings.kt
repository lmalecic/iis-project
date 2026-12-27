package com.lmalecic.iis.backend.contenttype.contentful.mapping.validations

import com.lmalecic.iis.backend.contenttype.contentful.ContentfulValidationDto
import com.lmalecic.iis.backend.contenttype.exception.requireValidContentType
import kotlin.reflect.KClass

internal inline fun <R : ContentfulValidationDto, T : Any> List<R>.mapValidations(create: () -> T, applyRule: T.(R) -> Unit): T? {
    if (this.isEmpty()) return null

    val validations = create()
    val seen = mutableSetOf<KClass<out ContentfulValidationDto>>()

    this.forEach { rule ->
        requireValidContentType(seen.add(rule::class)) { "Duplicate Contentful validation rule '${rule::class.simpleName}'." }
        validations.applyRule(rule)
    }

    return validations
}