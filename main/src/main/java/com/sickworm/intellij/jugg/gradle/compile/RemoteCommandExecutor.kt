package com.sickworm.intellij.jugg.gradle.compile

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.compiler.RemoteCommandExecutionResult
import com.sickworm.intellij.jugg.compiler.RemoteCommandTargetResolution
import com.sickworm.intellij.jugg.ide.bean.JuggGradleCompileOptions
import com.sickworm.intellij.jugg.logger.getInstance
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Shared executor for running one non-interactive shell command in the configured remote project directory
 * with bounded output capture, timeout cancellation, and SSH secret redaction.
 */
class RemoteCommandExecutor(private val logger: Logger) {
    fun resolveTarget(options: JuggGradleCompileOptions?): RemoteCommandTargetResolution =
        RemoteCommandTargetResolution(available = false, errorMessage = "Remote commands disabled")
    fun execute(options: JuggGradleCompileOptions?, command: String, timeoutSeconds: Int): RemoteCommandExecutionResult =
        RemoteCommandExecutionResult(exitCode = -1, timedOut = false, target = "", remoteProjectPath = "", errorMessage = "Remote commands disabled")
    companion object {
        internal fun formatTarget(options: JuggGradleCompileOptions): String = ""
        fun redactSecret(text: String, secret: String): String = if (secret.isBlank()) text else text.replace(secret, "[REDACTED]")
    }
}
