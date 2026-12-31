package com.sickworm.intellij.jugg.server
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.sickworm.intellij.jugg.server.protocols.HotUpdateData
class IdeaHotUpdateCoordinator(juggServer: JuggServer, logger: Logger) {
    fun init(project: Project) = Unit
    fun checkHotUpdate(isPositiveCheck: Boolean): HotUpdateData? = null
    fun downloadAndInstallUpdate(hotUpdateData: HotUpdateData) { throw UnsupportedOperationException("Updates disabled") }
}
