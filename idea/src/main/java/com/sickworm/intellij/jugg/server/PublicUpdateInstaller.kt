@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.server

import com.intellij.openapi.project.Project
import com.sickworm.intellij.jugg.platform.PlatformApi

/** Official binaries must not replace the reviewed internal build. */
class PublicUpdateInstaller {
    fun openUpdate(project: Project, publicUpdateInfo: PublicUpdateInfo) {
        PlatformApi.showDialog(
            title = "Jugg Internal",
            content = "Install a reviewed internal ZIP from your internal build process.",
            isShowCancelButton = false,
        )
    }
}
