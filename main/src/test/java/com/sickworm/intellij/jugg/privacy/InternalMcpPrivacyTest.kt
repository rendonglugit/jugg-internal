package com.sickworm.intellij.jugg.privacy

import com.sickworm.intellij.jugg.ai.mcp.McpLocalServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.net.Socket
import org.mockito.Mockito
import org.mockito.ArgumentMatchers
import org.mockito.kotlin.mock

class InternalMcpPrivacyTest {
    @After fun stop() = McpLocalServer.stop()

    @Test fun `browser origins and untrusted hosts are rejected before dispatch`() {
        McpLocalServer.start()
        assertTrue(McpLocalServer.isRunning())
        assertEquals(403, request("localhost", "https://attacker.example"))
        assertEquals(403, request("attacker.example", null))
        assertEquals(400, request("127.0.0.1", null))
        assertEquals(400, request("localhost", null))
    }

    @Test fun `MCP binds exclusively to loopback at the network boundary`() {
        val addresses = mutableListOf<InetSocketAddress>()
        val server = mock<HttpServer>()
        Mockito.mockStatic(HttpServer::class.java).use { factory ->
            factory.`when`<HttpServer> {
                HttpServer.create(ArgumentMatchers.any(InetSocketAddress::class.java), ArgumentMatchers.anyInt())
            }.thenAnswer {
                addresses.add(it.getArgument(0))
                server
            }
            McpLocalServer.start()
            try {
                assertEquals(1, addresses.size)
                assertTrue(addresses.single().address.isLoopbackAddress)
                assertFalse(addresses.single().address.isAnyLocalAddress)
            } finally {
                McpLocalServer.stop()
            }
        }
    }

    private fun request(host: String, origin: String?): Int {
        Socket("127.0.0.1", McpLocalServer.getPort()).use { socket ->
            socket.soTimeout = 3000
            val originHeader = origin?.let { "Origin: $it\r\n" } ?: ""
            socket.getOutputStream().write(("POST /jugg-mcp HTTP/1.1\r\n" +
                    "Host: $host:${McpLocalServer.getPort()}\r\n$originHeader" +
                    "Content-Type: application/json\r\nContent-Length: 2\r\nConnection: close\r\n\r\n[]").toByteArray())
            return socket.getInputStream().bufferedReader().readLine().split(" ")[1].toInt()
        }
    }
}
