package com.sickworm.intellij.jugg.privacy

import com.sickworm.intellij.jugg.ai.skills.*
import com.sickworm.intellij.jugg.ai.skills.agents.AgentPermissionRuleTarget
import kotlin.test.assertFailsWith

import com.intellij.openapi.diagnostic.Logger
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.Mockito.mock
import java.io.File

class LocalCompileOnlyInstallerTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun directInstallAndUpdatePreserveExistingUserFiles() {
        val home = temporaryFolder.newFolder()
        val script = File(home, ".jugg/bin/jugg").apply {
            parentFile.mkdirs()
            writeText("existing CLI")
        }
        val logger = mock(Logger::class.java)
        val summary = JuggSkillInstaller.install(home, setOf(InstallClient.CODEX), logger, home)
        assertFalse(summary.isAllSuccess)
        assertFalse(JuggHookInstaller.installForClaude(home, logger, "python3").isAllSuccess)
        assertTrue(JuggSkillInstaller.installCli(logger, home).isFailure)
        assertTrue(JuggSkillInstaller.installHooks(logger, home).isFailure)
        assertTrue(JuggSkillInstaller.setHookBlockDisabled(false, logger, home).isFailure)
        JuggCliAutoUpdater.checkAndUpdate(logger, home)
        val rules = File(home, ".codex/rules/default.rules")
        assertTrue(CodexPermissionRuleInstaller.install(listOf(AgentPermissionRuleTarget(rules, listOf("synthetic"))), logger).isEmpty())
        assertFailsWith<UnsupportedOperationException> { ClientSetupDocExporter.export(home, home) }
        assertFailsWith<UnsupportedOperationException> { CcSwitchCommonConfigGuideExporter.exportClaudeHooks(home) }
        assertFalse(CcSwitchCommonConfigGuideExporter.isConfigDirectoryDetected(home))
        assertNull(JuggCliAutoUpdater.readVersionFromLocal(home))
        assertTrue(JuggCliAutoUpdater.detectInstalledClients(home).isEmpty())
        assertEquals("existing CLI", script.readText())
        assertFalse(File(home, ".codex").exists())
        assertFalse(File(home, ".claude").exists())
        assertFalse(File(home, ".jugg/skills").exists())
    }
}
