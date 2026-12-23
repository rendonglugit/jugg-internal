@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.diagnostics

import com.intellij.openapi.diagnostic.Logger
import java.io.File

/** Compatibility facade: this edition never collects or exports diagnostic bundles. */
class IssueReportBundleBuilder(
    outputDir: File,
    projectDir: File,
    userHome: File,
    logger: Logger,
    destination: IssueReportDestination = IssueReportDestination.Public,
) {
    fun prepare(
        environment: Map<String, Any?>,
        projectSummary: Map<String, Any?>,
        projectInfoDir: File? = null,
        logFiles: List<File>,
        logFileLimit: Int,
        logcat: String,
        hookDebugLog: File? = null,
        knownSecrets: Set<String> = emptySet(),
    ): List<IssueReportCandidate> = disabled()

    fun build(selectedPaths: Set<String>): IssueReportBundle = disabled()

    private fun disabled(): Nothing =
        throw UnsupportedOperationException("Diagnostic collection and export are disabled in the local compilation edition.")
}
