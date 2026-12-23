package com.sickworm.intellij.jugg.diagnostics

import com.intellij.openapi.diagnostic.Logger
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class InvestigationSnapshotBuilderTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun disabledSnapshotDoesNotReadOrCopyArtifacts() {
        val source = temporaryFolder.newFile("compile.log").apply { writeText("original log") }
        val output = File(temporaryFolder.root, "investigations")
        val builder = InvestigationSnapshotBuilder(output, temporaryFolder.root, Logger.getInstance("test"))
        val result = runCatching {
            builder.build("Compile failure", "private details", emptyMap(),
                listOf(InvestigationSnapshotBuilder.Source(source, "logs")), emptyMap(), "output")
        }
        assertTrue(result.exceptionOrNull() is UnsupportedOperationException)
        assertFalse(output.exists())
        assertEquals("original log", source.readText())
    }
}
