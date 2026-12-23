@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.ai.skills

import com.intellij.openapi.diagnostic.Logger
import java.io.File

/** No CLI auto-updates, installed client detection, or local skill reads. */
object JuggCliAutoUpdater {
    fun resetForTest() = Unit
    fun checkAndUpdate(logger: Logger, userHome: File = File(System.getProperty("user.home"))) = Unit
    fun readVersionFromZip(): String? = null
    fun readVersionFromLocal(skillDir: File): String? = null
    fun detectInstalledClients(userHome: File): Set<InstallClient> = emptySet()
}
