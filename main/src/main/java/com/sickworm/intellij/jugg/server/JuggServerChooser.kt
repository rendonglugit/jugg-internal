@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.server

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.diagnostics.IssueReportDestination
import com.sickworm.intellij.jugg.server.protocols.ServerRule

/** Internal builds never discover, probe, or restore backend servers. */
class JuggServerChooser(logger: Logger) {
    fun hasAvailableServer(): Boolean = false
    val availableServerUrl: String? get() = null
    val issueReportDestination: IssueReportDestination get() = IssueReportDestination.Public
    fun updateServer(serverRules: List<ServerRule>?) = Unit
    fun updateServerIfExpired(isForce: Boolean = false) = Unit
    fun updateServerWithForbidCurrentUrl(forbidUrl: String?): Boolean = false
    val customServerUrl: String get() = ""
    fun setCustomServer(newServerUrl: String? = null) = Unit
}
