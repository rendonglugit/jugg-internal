package com.sickworm.intellij.jugg.compiler.custom

import com.intellij.openapi.Disposable
import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.compiler.ICompileContext
import com.sickworm.intellij.jugg.compiler.ICompiler
import com.sickworm.intellij.jugg.logger.getInstance
import com.sickworm.intellij.jugg.server.JuggServer
import com.sickworm.intellij.jugg.server.protocols.CustomCompilerInfo
import java.io.File
import java.net.URLClassLoader
import java.util.*

/**
 * CustomCompilerManager coordinates custom workflows.
 */
class CustomCompilerManager(
    private val projectDir: File,
    private val customCompilerDir: File,
    private val juggServer: JuggServer,
    logger: Logger,
) {

    private val logger = logger.getInstance("CustomCompilerManager")

    private var customCompilerJars = listOf<File>()

    fun updateCustomCompilers(customCompilers: List<CustomCompilerInfo>?) {
        // Configured or cached download paths must not introduce unreviewed executable code.
        customCompilerJars = emptyList()
        this.customCompilers = emptyList()
    }

    fun setCustomCompilerJars(jars: List<File>) {
        customCompilerJars = emptyList()
        customCompilers = emptyList()
    }

    private var customCompilers: List<ICompiler> = listOf()

    private var compileContext: ICompileContext? = null
    private var compileParentDisposable: Disposable? = null

    @Synchronized
    fun init(context: ICompileContext, parent: Disposable) {
        logger.debug("init")
        this.compileContext = context
        this.compileParentDisposable = parent
        this.customCompilers = emptyList()
    }

    private fun initCompilers(): List<ICompiler> {
        logger.debug("initCompilers")
        val context = compileContext ?: return emptyList()
        val parent = compileParentDisposable ?: return emptyList()
        val urls = customCompilerJars.map { it.toURI().toURL() }.toTypedArray()
        val classLoader = URLClassLoader(urls, this::class.java.classLoader)
        val customCompilers = mutableListOf<ICompiler>()
        ServiceLoader.load(ICompilerCreator::class.java, classLoader).forEach {
            val compiler = it.create(context, parent)
            customCompilers.add(compiler)
        }
        logger.debug("initCompilers finished: $customCompilers")
        return customCompilers
    }

    @Synchronized
    fun getCustomCompilers(): List<ICompiler> {
        if (customCompilerJars.isNotEmpty() && customCompilers.isEmpty()) {
            customCompilers = initCompilers()
        }
        return customCompilers
    }

}
