@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.server

import com.google.gson.annotations.SerializedName
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.sickworm.intellij.jugg.diagnostics.IssueReportDestination
import com.sickworm.intellij.jugg.logger.JuggLogger
import com.sickworm.intellij.jugg.project.runtime.JuggGlobalPathManager
import com.sickworm.intellij.jugg.project.runtime.JuggPathManager
import com.sickworm.intellij.jugg.runtime.PluginInfoReader
import com.sickworm.intellij.jugg.project.runtime.RuntimeInfo
import com.sickworm.intellij.jugg.compiler.ui.RunResult
import com.sickworm.intellij.jugg.server.protocols.HotUpdateData
import com.sickworm.intellij.jugg.server.protocols.ServerRule
import com.sickworm.intellij.jugg.server.protocols.VersionData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File

/** Retains upstream call contracts without collecting, persisting, or transmitting telemetry. */
class JuggServer(
    val projectName: String,
    private val pathManager: JuggPathManager,
    private val coroutineScope: CoroutineScope,
    private val runtimeInfo: RuntimeInfo,
    private val loggerArg: Logger,
    private val eventLocalStore: JuggEventLocalStore = JuggEventLocalStore(
        JuggGlobalPathManager.actionDbFile, loggerArg,
    ),
) : CoroutineScope by coroutineScope {
    constructor(projectName: String, pathManager: JuggPathManager, coroutineScope: CoroutineScope, logger: Logger)
        : this(projectName, pathManager, coroutineScope, RuntimeInfo("ide", PluginInfoReader.getPluginVersion(), "", ""), logger)

    val username: String = ""
    val version: String = runtimeInfo.runtimeVersion
    val hasAvailableServer: Boolean get() = false
    val availableServerUrl: String? get() = null
    val issueReportDestination: IssueReportDestination get() = IssueReportDestination.Public

    fun afterFullCompile() = Unit
    fun onCompile() = Unit
    fun checkUpdate(onComplete: (VersionData) -> Unit): Job = Job().apply { complete() }
    fun report(fill: ReportEventData.() -> Unit): Job = Job().apply { complete() }
    fun report(data: ReportEventData): Job = Job().apply { complete() }
    fun updateServer(servers: List<ServerRule>?) = Unit
    fun setCustomServer(serverUrl: String? = null) = Unit
    val customServerUrl: String get() = ""
    fun initialize() = Unit
    fun reportRunFailure(result: RunResult, isEligible: Boolean, autoUploadFailureLogs: Boolean, autoUploadFailureLogsExcludeRegex: String?, projectModuleCount: Int) = Unit
    fun uploadFailureLogs(failedReason: String, errorDetail: String?, projectModuleCount: Int): Job =
        Job().apply { complete() }
    fun checkHotUpdate(isPositiveCheckout: Boolean): HotUpdateData? = null

    fun downloadFile(url: String, targetFile: File) {
        throw UnsupportedOperationException("Downloads are disabled in the internal build")
    }

    fun launchSafe(block: suspend CoroutineScope.() -> Unit) {
        launch {
            try {
                block()
            } catch (e: Exception) {
                loggerArg.warn("Local background task failed", e)
            }
        }
    }
}

internal fun selectRecentFailureLogs(logDir: File): List<File> {
    return logDir.listFiles().orEmpty()
        .filter { file ->
            file.isFile && file.name.startsWith("compile_") && file.name.endsWith(".log") &&
                    !file.name.startsWith("compile_latest")
        }
        .sortedByDescending { it.lastModified() }
        .take(2)
}


/**
 * ReportEventData carries version, ideVersion, username, and projectId.
 */
data class ReportEventData(
    @SerializedName("version")
    var version: String,
    @SerializedName("ide_version")
    var ideVersion: String,
    @SerializedName("username")
    var username: String,
    @SerializedName("project_id")
    var projectId: String,
    @SerializedName("session_id")
    var sessionId: String,
    @SerializedName("action")
    var action: String,
    @SerializedName("is_success")
    var isSuccess: Boolean,
    @SerializedName("cost_time")
    var costTime: Long,
    @SerializedName("detail")
    var detail: String?
) {
    constructor() : this("", "", "", "", "", "", true, 0, null)
}
