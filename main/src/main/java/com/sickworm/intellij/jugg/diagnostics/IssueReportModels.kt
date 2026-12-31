package com.sickworm.intellij.jugg.diagnostics

import java.io.File

/** All destinations resolve to a redacted local export in the internal build. */
class IssueReportDestination private constructor(
    val backendServerUrl: String?,
) {
    val uploadUrl: String = ""
    val redactLogs: Boolean get() = true

    companion object {
        const val PUBLIC_REPORT_URL = ""
        val Public = IssueReportDestination(null)

        fun backend(serverUrl: String): IssueReportDestination {
            require(serverUrl.isNotBlank()) { "Backend URL must not be blank" }
            return Public
        }
    }
}

enum class IssueReportSensitivity {
    LOW,
    MEDIUM,
    HIGH,
}

data class IssueReportEntry(
    val path: String,
    val size: Long,
    val sensitivity: IssueReportSensitivity,
    val redaction: String = "completed",
)

data class IssueReportCandidate(
    val entry: IssueReportEntry,
    val file: File,
    val isSelectedByDefault: Boolean,
) {
    val path: String get() = entry.path
}

data class IssueReportBundle(
    val reportId: String,
    val file: File,
    val entries: List<IssueReportEntry>,
    val destination: IssueReportDestination = IssueReportDestination.Public,
)

data class IssueReportUploadResult(
    val isSuccess: Boolean,
    val reportId: String?,
    val errorMessage: String?,
)
