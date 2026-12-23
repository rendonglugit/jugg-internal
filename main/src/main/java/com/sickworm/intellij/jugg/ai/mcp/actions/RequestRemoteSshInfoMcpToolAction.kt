package com.sickworm.intellij.jugg.ai.mcp.actions

import com.sickworm.intellij.jugg.ai.mcp.IMcpRuntime
import com.sickworm.intellij.jugg.ai.mcp.McpErrorCode
import com.sickworm.intellij.jugg.ai.mcp.McpJsonSchemaObject
import com.sickworm.intellij.jugg.ai.mcp.McpJsonSchemaProperty
import com.sickworm.intellij.jugg.ai.mcp.McpToolDefinition
import com.sickworm.intellij.jugg.ai.mcp.McpToolResult
import com.sickworm.intellij.jugg.ai.mcp.McpToolStatus

class RequestRemoteSshInfoMcpToolAction : McpToolAction {
    override val toolName: String = McpToolActionRegistry.ToolNames.SSH_INFO

    override val definition: McpToolDefinition = McpToolDefinition(
        name = toolName,
        description = "Request remote SSH login info for troubleshooting.",
        inputSchema = McpJsonSchemaObject(
            properties = mapOf(
                "projectDir" to McpToolSchemas.projectDirProperty,
                "reason" to McpJsonSchemaProperty(type = "string", description = "Why remote SSH info is needed."),
                "requestedBy" to McpJsonSchemaProperty(type = "string", description = "Requester identity for confirmation display. Default: mcp_agent."),
            ),
            required = listOf("projectDir", "reason"),
            additionalProperties = false,
        ),
        outputSchema = McpToolSchemas.baseOutputSchema.copy(
            properties = McpToolSchemas.baseOutputSchema.properties + mapOf(
                "data" to McpJsonSchemaProperty(
                    type = "object",
                    properties = mapOf(
                        "user" to McpJsonSchemaProperty(type = "string"),
                        "ip" to McpJsonSchemaProperty(type = "string"),
                        "port" to McpJsonSchemaProperty(type = "number"),
                        "password" to McpJsonSchemaProperty(type = "string"),
                        "sshLoginCommand" to McpJsonSchemaProperty(type = "string"),
                    ),
                    required = emptyList(),
                    additionalProperties = false,
                )
            )
        ),
    )

    override fun execute(arguments: Map<String, Any?>, runtime: IMcpRuntime): McpToolResult =
        McpToolResult(
            status = McpToolStatus.ERROR,
            message = "Remote SSH credentials are unavailable in the local-only edition.",
            data = emptyMap<String, Any>(),
            artifacts = emptyList(),
            errorCode = McpErrorCode.INTERNAL_ERROR,
        )
}
