package com.lmalecic.iis.client.ui.state

internal sealed interface Status {
    val message: String

    data class Success(override val message: String = "Completed successfully.") : Status

    data class Error(
        override val message: String = "Something went wrong.",
        val errors: List<String> = emptyList(),
    ) : Status

    data class InProgress(override val message: String = "In progress...") : Status
}
