package com.lmalecic.iis.backend.contenttype.exception

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract

class InvalidContentTypeException(message: String) : RuntimeException(message)

@OptIn(ExperimentalContracts::class)
inline fun requireValidContentType(condition: Boolean, lazyMessage: () -> String) {
    contract {
        returns() implies condition
    }

    if (!condition) throw InvalidContentTypeException(lazyMessage())
}

@OptIn(ExperimentalContracts::class)
inline fun <T : Any> requireValidContentTypeNotNull(value: T?, lazyMessage: () -> String): T {
    contract {
        returns() implies (value != null)
    }

    if (value == null) throw InvalidContentTypeException(lazyMessage())

    return value
}