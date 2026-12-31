package com.sickworm.intellij.jugg.diagnostics

import com.intellij.execution.ui.ConsoleView
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.sickworm.intellij.jugg.compiler.CompileUiHandler
import com.sickworm.intellij.jugg.compiler.ui.RunResult
import com.sickworm.intellij.jugg.deploy.DeployFileManager
import com.sickworm.intellij.jugg.deploy.IDeployHistoryManager
import com.sickworm.intellij.jugg.deploy.IDeployTargetManager
import com.sickworm.intellij.jugg.ide.bean.JuggGradleCompileOptions
import com.sickworm.intellij.jugg.ide.logic.IJuggConfigurationRunner
import com.sickworm.intellij.jugg.ide.ui.JuggControlPanelController
import com.sickworm.intellij.jugg.compiler.context.CompileContextManager
import com.sickworm.intellij.jugg.project.runtime.JuggPathManager
import com.sickworm.intellij.jugg.project.runtime.TaskRunnerManager
import com.sickworm.intellij.jugg.server.JuggServer

/** AI diagnostics are not available in the local compile-only edition. */
class AskAiInvestigation(
    private val project: Project,
    private val pathManager: JuggPathManager,
    private val deployTargetManager: IDeployTargetManager,
    private val compileContextManager: CompileContextManager,
    private val deployFileManager: DeployFileManager,
    private val deployHistoryManager: IDeployHistoryManager,
    private val taskRunnerManager: TaskRunnerManager,
    private val juggServer: JuggServer,
    private val controlPanelController: JuggControlPanelController,
    private val logger: Logger,
) {
    fun wrapCompileUiHandler(
        delegate: CompileUiHandler,
        console: ConsoleView,
        options: JuggGradleCompileOptions,
        startedAt: Long,
    ): CompileUiHandler = delegate

    fun askAi(runner: IJuggConfigurationRunner) {
        logger.warn("AI diagnostics are disabled in the local compile-only edition.")
    }

    fun preserveCompileFailure(
        options: JuggGradleCompileOptions,
        result: RunResult,
        startedAt: Long,
        taskOutput: String,
    ): InvestigationSnapshotBuilder.Snapshot? = null
}

// Kept for source compatibility; task completion and output remain with the original handler.
internal class AskAiCompileUiHandler(
    private val delegate: CompileUiHandler,
    project: Project,
    console: ConsoleView,
    options: JuggGradleCompileOptions,
    investigation: AskAiInvestigation,
    userActions: JuggControlPanelController,
    startedAt: Long,
) : CompileUiHandler by delegate
