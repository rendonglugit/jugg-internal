@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.ai.skills

import java.io.File

/** Agent configuration export is unavailable. */
object CcSwitchCommonConfigGuideExporter {
    fun isConfigDirectoryDetected(userHome: File = File(System.getProperty("user.home"))): Boolean = false
    fun exportClaudeHooks(userHome: File = File(System.getProperty("user.home"))): File =
        throw UnsupportedOperationException("Agent config export is disabled in the local compilation edition.")
}
