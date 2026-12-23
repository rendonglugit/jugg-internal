package com.sickworm.intellij.jugg.diagnostics

import com.sickworm.intellij.jugg.compiler.CompileUiHandler
import com.sickworm.intellij.jugg.compiler.ui.RunResult
import org.junit.Assert.*
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.mock

class AskAiInvestigationTest {
    @Test
    fun failedCompileStillCompletesWithoutInvestigation() {
        val delegate = mock<CompileUiHandler>()
        val investigation = mock<AskAiInvestigation>()
        val handler = AskAiCompileUiHandler(delegate, mock(), mock(), mock(), investigation, mock(), 123L)
        handler.onEnd(RunResult.FAILED)
        Mockito.verify(delegate).onEnd(RunResult.FAILED)
        Mockito.verifyNoInteractions(investigation)
    }
}
