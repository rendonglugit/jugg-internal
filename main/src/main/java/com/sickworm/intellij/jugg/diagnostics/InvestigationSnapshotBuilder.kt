package com.sickworm.intellij.jugg.diagnostics

import com.intellij.openapi.diagnostic.Logger
import java.io.File

/** Disabled snapshot entry point retained for source compatibility. */
class InvestigationSnapshotBuilder(
    private val outputDir: File,
    private val projectDir: File,
    private val logger: Logger,
) {
    /** Identifies an existing artifact, its local state, and its deployment ownership. */
    data class Source(
        val file: File,
        val category: String,
        val targetApkPaths: List<String> = emptyList(),
        val deployPath: String? = null,
    )

    /** Contains the persisted evidence location, copyable prompt, and collection failure count. */
    data class Snapshot(val directory: File, val prompt: String, val missingCount: Int)

    /** Rejects evidence collection before any file is read or written. */
    fun build(
        problemType: String,
        description: String,
        environment: Map<String, Any?>,
        sources: List<Source>,
        evidenceFailures: Map<String, String>,
        taskOutput: String,
        textEvidence: Map<String, String> = emptyMap(),
    ): Snapshot {
        throw UnsupportedOperationException("AI investigation snapshots are disabled in the local compile-only edition.")
    }
}
