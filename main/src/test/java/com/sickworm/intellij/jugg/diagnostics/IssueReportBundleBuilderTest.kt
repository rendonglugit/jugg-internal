package com.sickworm.intellij.jugg.diagnostics

import com.intellij.openapi.diagnostic.Logger
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.kotlin.mock
import kotlin.test.assertFailsWith

class IssueReportBundleBuilderTest {
    @get:Rule val temporary = TemporaryFolder()

    @Test fun `disabled diagnostics do not read files or create a report directory`() {
        val output = temporary.root.resolve("reports")
        val source = temporary.root.resolve("missing-private-log.txt")
        val builder = IssueReportBundleBuilder(output, temporary.root, temporary.root, mock<Logger>())
        assertFailsWith<UnsupportedOperationException> {
            builder.prepare(mapOf("secret" to "dummy"), emptyMap(),
                logFiles = listOf(source), logFileLimit = 1, logcat = "synthetic-only")
        }
        assertFailsWith<UnsupportedOperationException> { builder.build(emptySet()) }
        assertFalse(output.exists())
        assertFalse(source.exists())
    }
}
