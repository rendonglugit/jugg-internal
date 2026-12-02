@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.gradle.compile

import com.intellij.openapi.project.Project
import com.sickworm.intellij.jugg.ide.bean.JuggGradleCompileOptions
import com.sickworm.intellij.jugg.logger.JuggLogger
import com.sickworm.intellij.jugg.project.JuggException
import com.sickworm.intellij.jugg.project.data.ModuleBuildPathInfo
import com.sickworm.intellij.jugg.project.dependency.DependencyDiffResultSet
import java.io.File

/** Rejects remote work before reading credentials, starting SSH, or synchronizing source files. */
class RemoteGradleCompileClient(
    private val project: Project,
    private val isRemoteWindows: Boolean = false,
    private val logger: com.intellij.openapi.diagnostic.Logger = JuggLogger.getInstance(project, "RemoteGradleCompileClient"),
) : IGradleCompileClient {
    override var terminalOutputListener = IGradleCompileClient.TerminalOutputListener.DEFAULT

    override fun login(juggGradleCompileOptions: JuggGradleCompileOptions) {
        throw JuggException.loginToRemoteFailed(DISABLED)
    }

    fun executeRemoteCommand(juggGradleCompileOptions: JuggGradleCompileOptions, command: String): Int {
        throw JuggException.loginToRemoteFailed(DISABLED)
    }

    override fun compileAndFetchResult(isOnlyFetchResult: Boolean): GradleCompileResult =
        GradleCompileResult.failed(false, DISABLED)

    override fun fetchClasspathResult(buildDirs: List<ModuleBuildPathInfo>): File? = null
    override fun fetchLibraryChanges(incDeployTimes: Int): DependencyDiffResultSet? = null
    override fun cancelAction(isByUser: Boolean) = Unit
    override fun dispose() = Unit

    companion object {
        private const val DISABLED = "Remote compilation and source transfer are disabled in the internal build. Select a local configuration."
    }
}
