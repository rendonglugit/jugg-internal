@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.server

import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.sickworm.intellij.jugg.server.protocols.HotUpdateData

/** Internal builds neither schedule hot updates nor install previously downloaded code. */
class JuggHotUpdateDownloader(juggServer: JuggServer, loggerArg: Logger) {
    fun init(project: Project) = Unit
    fun checkHotUpdate(isPositiveCheck: Boolean): HotUpdateData? = null
    fun downloadAndInstallUpdate(hotUpdateData: HotUpdateData) {
        throw UnsupportedOperationException("Hot updates are disabled in the internal build")
    }
}
