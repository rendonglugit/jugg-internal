package com.sickworm.intellij.jugg.privacy

import com.sickworm.intellij.jugg.ai.mcp.IMcpRuntime
import com.sickworm.intellij.jugg.ai.mcp.McpLocalServer
import com.sickworm.intellij.jugg.ai.mcp.McpToolStatus
import com.sickworm.intellij.jugg.ai.mcp.McpToolInvoker
import com.sickworm.intellij.jugg.ai.mcp.McpJsonRpcRequest
import com.sickworm.intellij.jugg.ai.mcp.actions.McpToolActionRegistry
import com.sickworm.intellij.jugg.ai.mcp.actions.PrepareIssueReportMcpToolAction
import com.sickworm.intellij.jugg.ai.mcp.actions.UploadIssueReportMcpToolAction
import com.sun.net.httpserver.HttpServer
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.mock

class InternalMcpPrivacyTest {
    @Test fun `MCP never creates a listener`() {
        Mockito.mockStatic(HttpServer::class.java).use { factory ->
            McpLocalServer.start()
            assertFalse(McpLocalServer.isRunning())
            factory.verifyNoInteractions()
        }
    }

    @Test fun `MCP default tool registry is empty`() {
        assertTrue(McpToolActionRegistry().listActions().isEmpty())
        assertTrue(McpToolActionRegistry.defaultActions().isEmpty())
    }

    @Test fun `diagnostic actions fail before touching runtime`() {
        val runtime = mock<IMcpRuntime>()
        assertEquals(McpToolStatus.ERROR, PrepareIssueReportMcpToolAction().execute(emptyMap(), runtime).status)
        assertEquals(McpToolStatus.ERROR, UploadIssueReportMcpToolAction().execute(emptyMap(), runtime).status)
        Mockito.verifyNoInteractions(runtime)
    }

    @Test fun `direct requests cannot invoke remote commands or inspect credentials`() {
        val runtime = mock<IMcpRuntime>()
        val invoker = McpToolInvoker("/synthetic", runtime)
        for (name in listOf("ssh-info", "remote-command", "export-apk", "report-issue", "devices")) {
            val response = invoker.invokeMcp(McpJsonRpcRequest(id = 1, method = "tools/call", params = mapOf("name" to name)))
            assertNotNull(response.result)
        }
        Mockito.verifyNoInteractions(runtime)
    }
}
