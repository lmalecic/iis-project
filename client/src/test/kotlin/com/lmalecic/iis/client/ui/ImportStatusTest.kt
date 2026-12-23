package com.lmalecic.iis.client.ui

import com.lmalecic.iis.client.contenttype.ContentTypeImportClient
import com.lmalecic.iis.client.contenttype.ImportValidationFailedResponse
import com.lmalecic.iis.client.contenttype.ValidationError
import com.lmalecic.iis.client.contenttype.exception.ImportFailedException
import com.lmalecic.iis.client.ui.state.Status
import com.lmalecic.iis.client.ui.viewmodel.ImportViewModel
import com.lmalecic.iis.dto.contenttype.ContentTypeDto
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path

class ImportStatusTest {
    @Test
    fun `status falls back to its state message when no message is supplied`() {
        assertEquals("Something went wrong.", Status.Error().message)
        assertEquals("Completed successfully.", Status.Success().message)
        assertEquals("In progress...", Status.InProgress().message)
        assertEquals("Custom message", Status.Error("Custom message").message)
    }

    @Test
    fun `import reports progress and success or validation failure`(@TempDir tempDir: Path) = runTest {
        var response = CompletableDeferred<ContentTypeDto>()
        var calls = 0
        val client = object : ContentTypeImportClient {
            override suspend fun importFile(file: File): ContentTypeDto {
                calls++
                return response.await()
            }
        }
        val model = ImportViewModel(this, client, StandardTestDispatcher(testScheduler))
        val file = tempDir.resolve("sample.json").toFile().apply { writeText("{}") }
        model.selectFile(file)
        assertNull(model.importStatus)

        model.confirm()
        model.confirm()
        testScheduler.runCurrent()
        assertEquals(1, calls)
        assertInstanceOf(Status.InProgress::class.java, model.importStatus)

        response.complete(ContentTypeDto(id = "article", name = "Article"))
        testScheduler.runCurrent()
        val success = Status.Success("Successfully imported Article with 0 fields.")
        assertEquals(success, model.importStatus)
        assertNull(model.selectedFile)
        assertNull(model.previewText)
        testScheduler.advanceTimeBy(2_999)
        testScheduler.runCurrent()
        assertEquals(success, model.importStatus)
        testScheduler.advanceTimeBy(1)
        testScheduler.runCurrent()
        assertNull(model.importStatus)

        response = CompletableDeferred()
        model.selectFile(file)
        model.confirm()
        response.completeExceptionally(
            ImportFailedException(
                ImportValidationFailedResponse(
                    detail = "Invalid file.",
                    errors = listOf(
                        ValidationError("Missing id.", line = 2, column = 3),
                        ValidationError("Invalid name.", path = "name"),
                    ),
                ),
                IllegalArgumentException(),
            )
        )
        testScheduler.runCurrent()
        assertEquals(
            Status.Error(
                message = "Invalid file.",
                errors = listOf("[Line 2, Column 3]\nMissing id.", "[name]\nInvalid name."),
            ),
            model.importStatus,
        )
        assertEquals(file, model.selectedFile)
    }
}
