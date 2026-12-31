package com.sickworm.intellij.jugg.project.runtime

import java.io.File

/** Local-only edition never relocates launchers, agent configuration, or deletes a previous root. */
class JuggGlobalDirectoryMigration(
    private val root: File = JuggGlobalPathManager.rootDir,
    private val userHome: File = File(System.getProperty("user.home")),
) {
    fun prepare(destination: File): Unit = throw UnsupportedOperationException("Global storage migration disabled")
    fun cleanupPreviousRoot() = Unit
}
