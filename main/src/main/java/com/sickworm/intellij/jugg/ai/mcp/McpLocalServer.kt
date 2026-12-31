package com.sickworm.intellij.jugg.ai.mcp

/** Compatibility facade: the internal local-only edition never starts an MCP listener. */
object McpLocalServer {
    fun start(onExternalActivity: () -> Unit = {}) = Unit
    fun stop() = Unit
    fun isRunning(): Boolean = false
    fun getPort(): Int = -1
}
