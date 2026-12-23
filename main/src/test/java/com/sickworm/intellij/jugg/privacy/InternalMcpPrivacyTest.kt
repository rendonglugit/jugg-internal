package com.sickworm.intellij.jugg.privacy

import com.sickworm.intellij.jugg.ai.mcp.IMcpRuntime
import com.sickworm.intellij.jugg.ai.mcp.McpLocalServer
import com.sickworm.intellij.jugg.ai.mcp.McpToolStatus
import com.sickworm.intellij.jugg.ai.mcp.actions.RequestRemoteSshInfoMcpToolAction
import com.sickworm.intellij.jugg.ai.mcp.actions.McpToolActionRegistry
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

    @Test fun `legacy SSH tool never reads runtime or discloses credentials`() {
        val runtime = mock<IMcpRuntime>()
        val result = RequestRemoteSshInfoMcpToolAction().execute(mapOf("reason" to "test"), runtime)
        assertEquals(McpToolStatus.ERROR, result.status)
        assertEquals(emptyMap<String, Any>(), result.data)
        Mockito.verifyNoInteractions(runtime)
    }
}
