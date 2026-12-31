package com.sickworm.intellij.jugg.ai.mcp.actions

import com.sickworm.intellij.jugg.ai.mcp.IMcpRuntime
import com.sickworm.intellij.jugg.ai.mcp.McpArtifact
import com.sickworm.intellij.jugg.ai.mcp.McpErrorCode
import com.sickworm.intellij.jugg.ai.mcp.McpJsonSchemaObject
import com.sickworm.intellij.jugg.ai.mcp.McpJsonSchemaProperty
import com.sickworm.intellij.jugg.ai.mcp.McpToolDefinition
import com.sickworm.intellij.jugg.ai.mcp.McpToolResult
import com.sickworm.intellij.jugg.ai.mcp.McpToolStatus
import com.sickworm.intellij.jugg.diagnostics.IssueReportBundleBuilder
import com.sickworm.intellij.jugg.diagnostics.IssueReportBundleReader
import com.sickworm.intellij.jugg.diagnostics.IssueReportEntry
import com.sickworm.intellij.jugg.diagnostics.IssueReportUploader
import com.sickworm.intellij.jugg.git.GitManager
import com.sickworm.intellij.jugg.ide.bean.JuggSettings
import com.sickworm.intellij.jugg.platform.PlatformApi
import com.sickworm.intellij.jugg.project.runtime.JuggGlobalPathManager
import com.sickworm.intellij.jugg.project.runtime.JuggPathManager
import com.sickworm.intellij.jugg.runtime.PluginInfoReader
import java.io.File

/** Prepares the exact redacted diagnostics archive that the CLI presents for confirmation. */
class PrepareIssueReportMcpToolAction : McpToolAction {
    override val toolName: String = McpToolActionRegistry.ToolNames.REPORT_PREPARE
    override val definition = McpToolDefinition(
        name = toolName,
        description = "Prepare a redacted Jugg diagnostics archive for user review before upload.",
        inputSchema = McpJsonSchemaObject(
            properties = mapOf(
                "projectDir" to McpToolSchemas.projectDirProperty,
                "serial" to McpToolSchemas.serialProperty,
            ),
            required = listOf("projectDir"),
            additionalProperties = false,
        ),
        outputSchema = reportOutputSchema(),
    )

    override fun execute(arguments: Map<String, Any?>, runtime: IMcpRuntime): McpToolResult =
        McpToolResult.internalErrorResult(toolName, "Diagnostics disabled in local-only build")

}

/** Uploads only the prepared diagnostics archive whose digest the user reviewed. */
class UploadIssueReportMcpToolAction : McpToolAction {
    override val toolName: String = McpToolActionRegistry.ToolNames.REPORT_UPLOAD
    override val definition = McpToolDefinition(
        name = toolName,
        description = "Verify and upload a diagnostics archive after explicit user confirmation.",
        inputSchema = McpJsonSchemaObject(
            properties = mapOf(
                "projectDir" to McpToolSchemas.projectDirProperty,
                "reportId" to McpJsonSchemaProperty(type = "string", pattern = "^[0-9a-f]{8}$"),
                "sha256" to McpJsonSchemaProperty(type = "string", pattern = "^[0-9a-fA-F]{64}$"),
            ),
            required = listOf("projectDir", "reportId", "sha256"),
            additionalProperties = false,
        ),
        outputSchema = reportOutputSchema(),
    )

    override fun execute(arguments: Map<String, Any?>, runtime: IMcpRuntime): McpToolResult =
        McpToolResult.internalErrorResult(toolName, "Diagnostics upload disabled in local-only build")

}

internal fun reportUploadSuccessResult(reportId: String) = McpToolResult(
    status = McpToolStatus.OK,
    message = "Report uploaded. Jugg Report ID: $reportId",
    data = mapOf("reportId" to reportId),
)

private fun entryData(entry: IssueReportEntry): Map<String, Any> = mapOf(
    "path" to entry.path,
    "size" to entry.size,
    "sensitivity" to entry.sensitivity.name,
    "redaction" to entry.redaction,
)

private fun reportOutputSchema() = McpToolSchemas.baseOutputSchema
