package com.sickworm.intellij.jugg.ai.mcp

import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.sickworm.intellij.jugg.compiler.ForceGradleCompileHelper
import com.sickworm.intellij.jugg.compiler.IIncrementalCompileFallbackChecker
import com.sickworm.intellij.jugg.deploy.DeployFileManager
import com.sickworm.intellij.jugg.deploy.IDeployStateManager
import com.sickworm.intellij.jugg.deploy.IDeployTargetManager
import com.sickworm.intellij.jugg.ide.logic.IJuggConfigurationRunner
import com.sickworm.intellij.jugg.project.GitFileChangesDetector

class IdeaMcpRuntime(
    override val logger: Logger,
    override val project: Project,
    override val deployTargetManager: IDeployTargetManager,
    override val deployStateManager: IDeployStateManager,
    override val forceGradleCompileHelper: ForceGradleCompileHelper,
    override val juggConfigurationRunner: IJuggConfigurationRunner,
    override val deployFileManager: DeployFileManager,
    override val incrementalCompileFallbackChecker: IIncrementalCompileFallbackChecker,
    private val gitFileChangesDetector: GitFileChangesDetector,
) : IMcpRuntime {

    override fun refreshChangedFilesForStatus() {
        gitFileChangesDetector.updateChangedFiles()
    }

    companion object {
        /** Reject legacy callers without inspecting projects, devices, or request arguments. */
        fun invokeMcp(request: McpJsonRpcRequest): McpJsonRpcResponse =
            McpJsonRpcResponse(
                id = request.id,
                error = McpJsonRpcError(
                    code = McpJsonRpc.ErrorCode.MethodNotFound,
                    message = "MCP is unavailable in the local-only edition.",
                ),
            )
    }
}
