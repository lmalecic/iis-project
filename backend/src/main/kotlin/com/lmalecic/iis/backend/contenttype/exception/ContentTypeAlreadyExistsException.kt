package com.lmalecic.iis.backend.contenttype.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ResponseStatus

@ResponseStatus(HttpStatus.CONFLICT)
class ContentTypeAlreadyExistsException(val id: String) : RuntimeException("Content type $id already exists.")