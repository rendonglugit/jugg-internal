@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.diagnostics

import java.net.URI

/** Compatibility boundary: no HTTP client is created or invoked and no file is read. */
class IssueReportUploader(client: Any? = null) {
    fun upload(
        bundle: IssueReportBundle,
        autoUpload: IssueReportAutoUpload? = null,
        projectName: String? = null,
        username: String? = null,
        verifiedContent: ByteArray? = null,
    ): IssueReportUploadResult = IssueReportUploadResult(
        false, null, "Diagnostics upload is disabled in the internal build. Save diagnostics locally.",
    )

    companion object {
        fun validateUrl(value: String, allowHttpForBackend: Boolean = false): URI {
            val uri = runCatching { URI(value.trim()) }
                .getOrElse { throw IllegalArgumentException("Upload URL is invalid") }
            require(uri.isAbsolute && (uri.scheme.equals("https", ignoreCase = true) ||
                    allowHttpForBackend && uri.scheme.equals("http", ignoreCase = true))) {
                "Upload URL must use HTTPS unless targeting a configured backend"
            }
            require(uri.rawUserInfo == null) { "Upload URL must not contain credentials" }
            require(uri.rawQuery == null) { "Upload URL must not contain a query" }
            require(uri.rawFragment == null) { "Upload URL must not contain a fragment" }
            require(!uri.host.isNullOrBlank()) { "Upload URL must contain a host" }
            return uri
        }
    }
}

/** Metadata supplied only for automatic failure reports. */
data class IssueReportAutoUpload(
    val failedReason: String,
    val errorDetail: String?,
    val projectName: String,
    val username: String,
    val pluginVersion: String,
)
