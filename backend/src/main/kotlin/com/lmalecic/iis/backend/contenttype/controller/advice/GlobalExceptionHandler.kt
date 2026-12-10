package com.lmalecic.iis.backend.contenttype.controller.advice

import com.lmalecic.iis.backend.contenttype.importing.exception.ImportValidationException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ImportValidationException::class)
    fun handleImportValidation(error: ImportValidationException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(
            HttpStatus.UNPROCESSABLE_CONTENT,
            error.message.orEmpty()
        ).apply {
            setProperty("errors", error.errors)
        }
}