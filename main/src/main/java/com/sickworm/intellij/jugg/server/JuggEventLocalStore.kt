@file:Suppress("UNUSED_PARAMETER")

package com.sickworm.intellij.jugg.server

import com.intellij.openapi.diagnostic.Logger
import java.io.File

/** Kept for upstream compatibility; internal builds do not retain action telemetry. */
class JuggEventLocalStore(databaseFile: File, logger: Logger) {
    fun append(event: ReportEventData) = Unit
}
