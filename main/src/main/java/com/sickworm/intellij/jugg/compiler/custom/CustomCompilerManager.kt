package com.sickworm.intellij.jugg.compiler.custom
import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.compiler.ICompileContext
import com.sickworm.intellij.jugg.compiler.ICompiler
import com.sickworm.intellij.jugg.server.JuggServer
import com.sickworm.intellij.jugg.server.protocols.CustomCompilerInfo
import java.io.File

/** No external compiler may be downloaded or classloaded by the local-only runtime. */
class CustomCompilerManager(projectDir: File, customCompilerDir: File, juggServer: JuggServer, logger: Logger) : AutoCloseable {
    fun updateCustomCompilers(customCompilers: List<CustomCompilerInfo>?) = Unit
    fun setCustomCompilerJars(jars: List<File>) = Unit
    fun init(context: ICompileContext) = Unit
    fun getCustomCompilers(): List<ICompiler> = emptyList()
    override fun close() = Unit
}
