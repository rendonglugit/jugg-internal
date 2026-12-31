@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.ai.skills

import com.intellij.openapi.diagnostic.Logger
import java.io.File

/** No agent hook adapters, config writes or permission changes in this edition. */
object JuggHookInstaller {
    fun relocateManagedPaths(oldRoot: File, newRoot: File, userHome: File) = Unit
    fun installForClaude(userHome: File = File(System.getProperty("user.home")), logger: Logger, pythonCommand: String): HookInstallSummary =
        installForClients(setOf(InstallClient.CLAUDE), userHome, logger, pythonCommand)

    fun installForClients(clients: Set<InstallClient>, userHome: File = File(System.getProperty("user.home")), logger: Logger, pythonCommand: String): HookInstallSummary =
        HookInstallSummary(clients.map { HookInstallResult(it.cliName, "fail", "Hooks are disabled in the local compilation edition.") })
}

data class HookInstallResult(
    val path: String,
    val status: String,
    val reason: String?,
)

data class HookInstallSummary(
    val results: List<HookInstallResult>,
) {
    val isAllSuccess: Boolean
        get() = results.isNotEmpty() && results.all { it.status == "ok" || it.status == "already_installed" || it.status == "skip" }

    fun toDisplayText(): String {
        if (results.isEmpty()) {
            return ""
        }
        return results.joinToString("\n") { result ->
            val reasonText = if (result.reason.isNullOrBlank()) "" else " | reason=${result.reason}"
            "hook=${result.path} status=${result.status}$reasonText"
        }
    }
}
