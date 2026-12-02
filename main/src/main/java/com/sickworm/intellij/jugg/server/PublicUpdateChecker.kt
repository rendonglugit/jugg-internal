@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.server

import okhttp3.OkHttpClient

/**
 * Supported public update channels for Jugg when self-hosted backend server is not available.
 */
enum class UpdateChannel(val displayName: String) {
    MARKETPLACE("JetBrains Marketplace"),
    GITHUB("GitHub Releases"),
}

/**
 * Details of an available update detected from a public channel.
 */
data class PublicUpdateInfo(
    val channel: UpdateChannel,
    val targetVersion: String,
    val downloadUrl: String?,
    val releaseNotes: String?,
    val updateId: Long? = null,
    val webUrl: String? = null,
)

/**
 * Overall check outcome produced by [PublicUpdateChecker].
 */
data class PublicCheckResult(
    val updateInfo: PublicUpdateInfo?,
    val latestCheckedVersion: String?,
    val isAlreadyLatest: Boolean,
    val failedReason: String? = null,
)

/** Updates must be built from reviewed upstream source and installed as an internal ZIP. */
class PublicUpdateChecker(
    private val marketplaceUrl: String = DEFAULT_MARKETPLACE_URL,
    private val githubUrl: String = DEFAULT_GITHUB_URL,
    private val timeoutMs: Long = DEFAULT_TIMEOUT_MS,
    client: OkHttpClient? = null,
) {
    suspend fun check(currentVersion: String): PublicCheckResult = PublicCheckResult(
        updateInfo = null,
        latestCheckedVersion = null,
        isAlreadyLatest = false,
        failedReason = "Public updates are disabled in the internal build; install a reviewed internal ZIP.",
    )

    companion object {
        const val DEFAULT_MARKETPLACE_URL = ""
        const val DEFAULT_GITHUB_URL = ""
        const val MARKETPLACE_PAGE_URL = ""
        const val GITHUB_RELEASES_URL = ""
        const val DEFAULT_TIMEOUT_MS = 5000L
    }
}
