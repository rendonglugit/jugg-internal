package com.sickworm.intellij.jugg.privacy

import com.sickworm.intellij.jugg.project.runtime.JuggGlobalDirectoryMigration
import com.sickworm.intellij.jugg.ide.bean.JuggSettingDefinition
import com.sickworm.intellij.jugg.ide.bean.JuggSettingsEditor
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import kotlin.test.assertFailsWith

class InternalStoragePrivacyTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun `server settings cannot be configured through generic editor`() {
        val keys = JuggSettingDefinition.all.map { it.key }
        assertFalse("serverUrl" in keys)
        assertFalse("serverExpireTimeMill" in keys)
        assertFailsWith<IllegalArgumentException> { JuggSettingsEditor().set("serverUrl", "https://private.example", true) }
    }

    @Test fun `legacy migration marker never deletes previous storage or touches agent configuration`() {
        val previous = temp.newFolder("old")
        val root = temp.newFolder("new")
        val home = temp.newFolder("home")
        val evidence = previous.resolve("evidence.txt").apply { writeText("keep") }
        val config = home.resolve(".codex/config.toml").apply {
            parentFile.mkdirs()
            writeText("unchanged")
        }
        val marker = root.resolve(".migration.properties").apply {
            writeText("old=${previous.absolutePath}\nnew=${root.absolutePath}\npid=-1\n")
        }
        val destination = temp.root.resolve("another")
        val migration = JuggGlobalDirectoryMigration(root, home)
        migration.cleanupPreviousRoot()
        assertFailsWith<UnsupportedOperationException> { migration.prepare(destination) }
        assertEquals("keep", evidence.readText())
        assertEquals("unchanged", config.readText())
        assertTrue(marker.isFile)
        assertFalse(destination.exists())
    }
}
