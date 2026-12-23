@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.ai.skills

import java.io.File

/** Agent setup document export is unavailable. */
object ClientSetupDocExporter {
    fun export(projectDir: File, userHome: File = File(System.getProperty("user.home"))): File =
        throw UnsupportedOperationException("Agent setup export is disabled in the local compilation edition.")
}
