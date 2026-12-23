@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.ai.skills

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.ai.skills.agents.AgentPermissionRuleTarget
import java.io.File

/** No agent rules are read or written. */
object CodexPermissionRuleInstaller {
    fun install(targets: List<AgentPermissionRuleTarget>, logger: Logger? = null): List<CodexPermissionRuleInstallResult> =
        emptyList()
}

data class CodexPermissionRuleInstallResult(
    val rulesFile: File,
    val status: String,
)
