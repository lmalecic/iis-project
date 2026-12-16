package com.lmalecic.iis.backend.contenttype.controller.advice

import com.lmalecic.iis.backend.contenttype.exception.InvalidContentTypeException
import com.lmalecic.iis.backend.contenttype.importing.ImportValidationException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ImportValidationException::class)
    fun handleImportValidation(exception: ImportValidationException): ProblemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.UNPROCESSABLE_CONTENT,
        exception.message.orEmpty()
    ).apply {
        setProperty("errors", exception.errors)
    }

    @ExceptionHandler(InvalidContentTypeException::class)
    fun handleInvalidContentTypeException(exception: InvalidContentTypeException): ProblemDetail = ProblemDetail.forStatusAndDetail(
        HttpStatus.UNPROCESSABLE_CONTENT,
        exception.message.orEmpty()
    )
}