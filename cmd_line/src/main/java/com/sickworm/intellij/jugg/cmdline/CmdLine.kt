package com.sickworm.intellij.jugg.cmdline

import kotlin.system.exitProcess

fun main(args: Array<String>) {
    val result = CmdLine().run(args)
    if (!result) {
        exitProcess(-1)
    }
    exitProcess(0)
}

class CmdLine {

    @Suppress("UNUSED_PARAMETER")
    fun run(args: Array<String>): Boolean {
        System.err.println("Standalone CLI is disabled in the Jugg local compilation edition. Use the IDE run configuration.")
        return false
    }

    enum class Command(
        val value: String,
    ) {
        BUILD_INCREMENTAL_APK("buildIncrementalApk"),
        FIND_NEAREST_BASE_COMMIT("findNearestBaseCommit"),
        GET_CHANGED_FILES("getChangedFiles"),
        BUILD_GRADLE_BASE("buildGradleBase"),
        ;
    }
}
