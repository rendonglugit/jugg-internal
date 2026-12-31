@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.ai.skills

import com.intellij.openapi.diagnostic.Logger
import java.io.File

/** No installer, agent discovery, file writes, or CLI resources in this edition. */
object JuggSkillInstaller {
    fun relocateWindowsCliPath(root: File, userHome: File) = Unit
    const val HOOK_BLOCK_DISABLED_FLAG_FILE_NAME = "DISABLE_BLOCK"

    fun install(projectDir: File, selectedClients: Set<InstallClient>, logger: Logger): InstallSummary =
        install(projectDir, selectedClients, logger, File(System.getProperty("user.home")))

    fun install(projectDir: File, selectedClients: Set<InstallClient>, logger: Logger, userHome: File): InstallSummary =
        InstallSummary(selectedClients.map { InstallAgentResult(it.cliName, "fail", listOf(DISABLED)) }.sortedBy { it.agent })

    fun getInstallDirs(client: InstallClient, userHome: File): List<File> = emptyList()
    fun ensureBundledSkillsHome(userHome: File): File = throw UnsupportedOperationException(DISABLED)
    fun installCli(logger: Logger, userHome: File = File(System.getProperty("user.home"))): Result<Unit> = disabled()
    fun resolveHooksDir(userHome: File): File = throw UnsupportedOperationException(DISABLED)
    fun setHookBlockDisabled(disabled: Boolean, logger: Logger, userHome: File = File(System.getProperty("user.home"))): Result<Unit> = disabled()
    fun installHooks(logger: Logger, userHome: File = File(System.getProperty("user.home"))): Result<Unit> = disabled()
    private fun disabled(): Result<Unit> = Result.failure(UnsupportedOperationException(DISABLED))
    private const val DISABLED = "Agent skills, CLI and hooks are disabled in the local compilation edition."
}

enum class InstallClient(val cliName: String) {
    CODEX("codex"),
    CLAUDE("claude"),
    GEMINI("gemini"),
    CODEBUDDY("codebuddy"),
    CURSOR("cursor"),
    AGENTS("agents"),
}

/** Holds the full selection from the install dialog. */
data class InstallOptions(
    val clients: Set<InstallClient>,
    val installCli: Boolean,
    val installHooks: Boolean = false,
) {
    val isEmpty: Boolean get() = clients.isEmpty() && !installCli && !installHooks

    fun hookClients(): Set<InstallClient> {
        return clients.ifEmpty { setOf(InstallClient.CLAUDE) }
    }

    fun skillClients(): Set<InstallClient> = clients

    val requiresHooks: Boolean get() = installHooks
    val requiresCli: Boolean get() = installCli || requiresHooks
}

data class InstallAgentResult(
    val agent: String,
    val skillStatus: String?,
    val reasons: List<String>,
)

data class InstallSummary(
    val results: List<InstallAgentResult>,
) {
    val isAllSuccess: Boolean
        get() = results.isNotEmpty() && results.all { it.skillStatus == "ok" }

    fun toDisplayText(): String {
        if (results.isEmpty()) {
            return "No client selected."
        }
        return results.joinToString("\n") { result ->
            val reasonText = if (result.reasons.isEmpty()) {
                ""
            } else {
                " | reasons=${result.reasons.joinToString(",")}"
            }
            "agent=${result.agent} skill=${result.skillStatus ?: "missing"}$reasonText"
        }
    }
}
