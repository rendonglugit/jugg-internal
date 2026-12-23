package com.sickworm.intellij.jugg.ai.mcp

import com.sickworm.intellij.jugg.ai.mcp.actions.McpToolActionRegistry
import org.junit.Assert
import org.junit.Test

class McpLocalServerTest {
    @Test
    fun localOnlyEditionNeverStartsListenerOrRegistersTools() {
        McpLocalServer.start()
        McpLocalServer.start()
        Assert.assertFalse(McpLocalServer.isRunning())
        Assert.assertEquals(-1, McpLocalServer.getPort())
        Assert.assertTrue(McpToolRegistry().listTools().isEmpty())
        Assert.assertFalse(McpToolRegistry().hasTool(McpToolActionRegistry.ToolNames.SSH_INFO))
        McpLocalServer.stop()
        Assert.assertFalse(McpLocalServer.isRunning())
    }
}
