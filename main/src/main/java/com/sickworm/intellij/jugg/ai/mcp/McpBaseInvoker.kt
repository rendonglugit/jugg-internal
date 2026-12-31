package com.sickworm.intellij.jugg.ai.mcp

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.ai.mcp.actions.GlobalMcpToolAction
import com.sickworm.intellij.jugg.ai.mcp.actions.McpToolActionRegistry

/**
 * McpBaseInvoker invokes mcp operations and maps outputs/errors.
 */
class McpBaseInvoker(
    private val toolRegistry: McpToolRegistry = McpToolRegistry(),
    private val resultMapper: McpResultMapper = McpResultMapper(),
) : IMcpInvoker {
    private val logger = Logger.getInstance("GlobalMcpInvoker")
    private val requestValidator = McpRequestValidator("", toolRegistry)

    @Synchronized
    override fun invokeMcp(request: McpJsonRpcRequest): McpJsonRpcResponse =
        resultMapper.toolError(request.id, McpErrorCode.TOOL_NOT_FOUND, "MCP disabled in local-only build")

    companion object {
        val mcpBaseInvoker = McpBaseInvoker()
    }
}
