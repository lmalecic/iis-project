package com.lmalecic.iis.backend.contenttype.importing.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.CONFLICT)
class ContentTypeAlreadyExistsException(val id: String) : RuntimeException("Content type with id '$id' already exists.")