package com.sickworm.intellij.jugg.ai.mcp

import org.junit.Assert
import org.junit.Test

class IdeaMcpRuntimeTest {
    @Test
    fun legacyCallsDoNotRouteOrDiscloseProjectInformation() {
        for (method in listOf("initialize", "tools/list", "tools/call")) {
            val result = IdeaMcpRuntime.invokeMcp(
                McpJsonRpcRequest(id = 10, method = method, params = mapOf("name" to "ssh-info")),
            )
            Assert.assertEquals(10, result.id)
            Assert.assertEquals(McpJsonRpc.ErrorCode.MethodNotFound, result.error?.code)
            Assert.assertNull(result.result)
            Assert.assertNull(result.error?.data)
        }
    }
}
