package com.sickworm.intellij.jugg.ai.skills

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.ai.skills.agents.InstallAgents
import java.io.File

enum class AgentSelectionMode {
    AUTO,
    ALL,
    EXPLICIT,
}

data class SkillsSetupRequest(
    val selectionMode: AgentSelectionMode = AgentSelectionMode.AUTO,
    val explicitClients: Set<InstallClient> = emptySet(),
    val installHooks: Boolean = true,
    val disableHookBlock: Boolean = false,
    val dryRun: Boolean = false,
    val listOnly: Boolean = false,
)

data class ClientInspection(
    val agent: String,
    val detected: Boolean,
    val skillInstalled: Boolean,
    val skillPaths: List<String>,
    val hookFiles: List<String>,
)

data class ClientSetupResult(
    val agent: String,
    val detected: Boolean,
    val skillStatus: String,
    val skillPaths: List<String>,
    val hookStatus: String,
    val hookFiles: List<String>,
    val reasons: List<String>,
)

data class SkillsSetupReport(
    val status: String,
    val message: String,
    val dryRun: Boolean,
    val listOnly: Boolean,
    val hooksEnabled: Boolean,
    val disableHookBlock: Boolean,
    val detectedClients: List<String>,
    val selectedClients: List<String>,
    val clients: List<ClientInspection>,
    val results: List<ClientSetupResult>,
) {
    val isSuccess: Boolean
        get() = status == "OK"
}

/**
 * Shared orchestration for detecting AI clients and installing Jugg skills and hooks
 * across both the IDE dialog and the standalone CLI.
 */
object JuggSkillsSetupService {
    fun parseClient(raw: String): InstallClient? = InstallClient.values().firstOrNull { it.cliName == raw.trim().lowercase() }
    fun isClientDetected(client: InstallClient, userHome: File = File(System.getProperty("user.home"))): Boolean = false
    fun detectClients(userHome: File = File(System.getProperty("user.home"))): Set<InstallClient> = emptySet()
    fun shouldAutoSelectClient(client: InstallClient, userHome: File = File(System.getProperty("user.home"))): Boolean = false
    fun selectAutoClients(userHome: File = File(System.getProperty("user.home"))): List<InstallClient> = emptyList()
    fun inspectClients(userHome: File = File(System.getProperty("user.home"))): List<ClientInspection> = emptyList()
    fun execute(request: SkillsSetupRequest, logger: Logger, userHome: File = File(System.getProperty("user.home")), projectDir: File = File("."), pythonCommandProvider: () -> String = { error("CLI disabled") }): SkillsSetupReport =
        SkillsSetupReport("ERROR", "AI agent integration disabled", request.dryRun, request.listOnly, false, false, emptyList(), emptyList(), emptyList(), emptyList())
}
