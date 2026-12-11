package com.lmalecic.iis.client.contenttype.exception

import com.lmalecic.iis.client.contenttype.ImportValidationFailedResponse

class ImportFailedException(
    val problem: ImportValidationFailedResponse,
    cause: Throwable,
) : Exception(problem.detail, cause)