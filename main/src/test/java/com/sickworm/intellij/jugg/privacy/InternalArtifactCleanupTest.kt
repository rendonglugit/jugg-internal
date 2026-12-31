package com.sickworm.intellij.jugg.privacy

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.project.ExpiredArtifactCleaner
import com.sickworm.intellij.jugg.project.JuggArtifactCleanupManager
import com.sickworm.intellij.jugg.project.runtime.JuggPathManager
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.Assume.assumeNoException
import org.junit.rules.TemporaryFolder
import org.mockito.kotlin.mock
import java.nio.file.Files
import java.util.concurrent.TimeUnit

class InternalArtifactCleanupTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun `cleanup expires historical investigations after seven days and preserves recent evidence`() {
        val project = temp.newFolder("project").canonicalFile
        val global = temp.newFolder("global").canonicalFile
        val manager = JuggPathManager(project, globalJuggRootDir = global)
        val root = manager.investigationDir.apply { mkdirs() }
        val now = System.currentTimeMillis()
        val old = root.resolve("old.zip").apply { writeText("old"); setLastModified(now - TimeUnit.DAYS.toMillis(8)) }
        val fresh = root.resolve("fresh.zip").apply { writeText("fresh"); setLastModified(now - TimeUnit.DAYS.toMillis(6)) }
        // The expiry rule is the same one wired into the IDE's background cleanup.
        JuggArtifactCleanupManager(manager, mock<Logger>()).cleanupLegacyEvidence()
        assertFalse(old.exists())
        assertEquals("fresh", fresh.readText())
    }

    @Test fun `expiry does not follow root directory or nested symbolic links`() {
        val root = temp.newFolder("artifacts").canonicalFile
        val outside = temp.newFolder("outside").canonicalFile
        val old = outside.resolve("keep.txt").apply { writeText("keep"); setLastModified(1L) }
        val nestedLink = root.resolve("linked").toPath()
        val rootLink = temp.root.canonicalFile.resolve("linked-root").toPath()
        try {
            Files.createSymbolicLink(nestedLink, outside.toPath())
            Files.createSymbolicLink(rootLink, outside.toPath())
        } catch (e: Exception) {
            assumeNoException(e)
        }
        assertEquals(0, ExpiredArtifactCleaner.cleanupExpiredFiles(root, mock<Logger>(), 7).deletedFiles)
        assertEquals(0, ExpiredArtifactCleaner.cleanupExpiredFiles(rootLink.toFile(), mock<Logger>(), 7).deletedFiles)
        assertEquals("keep", old.readText())
        assertTrue(Files.isSymbolicLink(nestedLink))
        assertTrue(Files.isSymbolicLink(rootLink))
    }
}
