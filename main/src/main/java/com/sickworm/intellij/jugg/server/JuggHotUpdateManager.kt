package com.sickworm.intellij.jugg.server

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.project.runtime.HotUpdateLoadManifest
import com.sickworm.intellij.jugg.project.runtime.StandaloneHotUpdateManifest
import com.sickworm.intellij.jugg.server.protocols.HotUpdateData
import java.io.File

/** Plugin self-update is disabled. Local Android app hot reload is independent. */
class JuggHotUpdateManager(
    private val juggServer: JuggServer,
    private val loadBaseBuildTime: String,
    val hotUpdateDir: File,
    logger: Logger,
) {
    val storageDir = File(hotUpdateDir, "jars")
    val loadManifestFile = File(hotUpdateDir, "load_manifest.json")
    val standaloneLoadManifestFile = File(hotUpdateDir, "standalone_load_manifest.json")
    val candidatesDir = File(hotUpdateDir, "candidates")
    val hotUpdateDataFile = File(hotUpdateDir, "hot_update_data.json")

    fun prepareUpdate(data: HotUpdateData): JuggHotUpdateResult =
        throw UnsupportedOperationException("Plugin updates disabled")
    fun cleanupExpiredJars(nowMillis: Long = System.currentTimeMillis()): List<File> = emptyList()
    internal fun resolveLoadManifest(embeddedBuildTime: String): HotUpdateLoadManifest? = null
    internal fun publishLoadManifest(manifest: HotUpdateLoadManifest): Unit =
        throw UnsupportedOperationException("Plugin updates disabled")
    internal fun resolveStandaloneLoadManifest(): StandaloneHotUpdateManifest? = null
    fun activateReinstallCandidate(activePluginBuildId: String): Boolean = false
    fun hasHotUpdateNotification(): Boolean = false
    fun consumeHotUpdateNotification(): HotUpdateData? = null
    fun readInstallUpdateNotification(): HotUpdateData? = null
    fun clearInstallUpdateNotification(expectedData: HotUpdateData): Boolean = false
    fun publishUpdateNotification(expectedData: HotUpdateData): Boolean = false
}

data class JuggHotUpdateResult(
    val previousVersion: String?,
    val jarFiles: List<File>,
    val standaloneJarFiles: List<File> = emptyList(),
    val standaloneBundleCandidate: File? = null,
)
