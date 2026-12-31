package com.sickworm.intellij.jugg.privacy

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.diagnostics.*
import com.sickworm.intellij.jugg.ide.bean.JuggSettings
import com.sickworm.intellij.jugg.project.runtime.JuggPathManager
import com.sickworm.intellij.jugg.project.runtime.RuntimeInfo
import com.sickworm.intellij.jugg.server.*
import com.sickworm.intellij.jugg.gradle.compile.RemoteGradleCompileClient
import com.sickworm.intellij.jugg.ide.bean.JuggGradleCompileOptions
import com.sickworm.intellij.jugg.JuggException
import com.intellij.openapi.project.Project
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.kotlin.mock
import kotlin.test.assertFailsWith
import java.util.concurrent.atomic.AtomicInteger

class InternalPrivacyTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun `manual and automatic reports never reach the HTTP transport`() {
        val calls = AtomicInteger()
        val client = OkHttpClient.Builder().addInterceptor {
            calls.incrementAndGet()
            error("Network transport must not run")
        }.build()
        val uploader = IssueReportUploader(client)
        val file = temp.newFile("report.zip").apply { writeText("private diagnostics") }
        for (destination in listOf(IssueReportDestination.Public,
            IssueReportDestination.backend("https://private.example"))) {
            val bundle = IssueReportBundle("test", file, emptyList(), destination)
            assertFalse(uploader.upload(bundle, projectName = "private-project", username = "private-user").isSuccess)
            assertFalse(uploader.upload(bundle, IssueReportAutoUpload("failure", "secret", "project", "user", "1")).isSuccess)
            assertFalse(uploader.upload(bundle, verifiedContent = byteArrayOf(1, 2, 3)).isSuccess)
        }
        assertEquals(0, calls.get())
        assertEquals("private diagnostics", file.readText())
    }

    @Test fun `public updates never reach the HTTP transport`() = runBlocking {
        val calls = AtomicInteger()
        val client = OkHttpClient.Builder().addInterceptor {
            calls.incrementAndGet()
            error("Network transport must not run")
        }.build()
        val result = PublicUpdateChecker(client = client).check("1.0")
        assertNull(result.updateInfo)
        assertFalse(result.isAlreadyLatest)
        assertEquals(0, calls.get())
    }

    @Test fun `remote compilation and commands fail before connecting or reading credentials`() {
        val options = mock<JuggGradleCompileOptions>()
        val client = RemoteGradleCompileClient(temp.newFolder(), logger = mock<Logger>())
        assertFailsWith<JuggException> { client.login(options) }
        assertFailsWith<JuggException> { client.executeRemoteCommand(options, "private command") }
        assertFalse(client.compileAndFetchResult(false).isSuccess)
        org.mockito.kotlin.verifyNoInteractions(options)
        client.dispose()
    }

    @Test fun `events do not collect identity or write action history with stale server settings`() = runBlocking {
        val logger = mock<Logger>()
        val database = temp.root.resolve("action.db")
        val previousUrl = JuggSettings.serverUrl
        val previousExpiry = JuggSettings.serverExpireTimeMill
        try {
            JuggSettings.serverUrl = "https://private.example"
            JuggSettings.serverExpireTimeMill = -1L
            val server = JuggServer("private-project", JuggPathManager(temp.newFolder()),
                CoroutineScope(Dispatchers.IO), RuntimeInfo("ide", "test", "", ""), logger, JuggEventLocalStore(database, logger))
            var collected = false
            server.report { collected = true; detail = "secret" }.join()
            server.report(ReportEventData()).join()
            server.uploadFailureLogs("secret", "secret", 1).join()
            assertFalse(collected)
            assertFalse(database.exists())
            assertEquals("", server.username)
            assertFalse(server.hasAvailableServer)
            assertNull(server.availableServerUrl)
            assertNull(server.checkHotUpdate(true))
            assertTrue(server.issueReportDestination.redactLogs)
        } finally {
            JuggSettings.serverUrl = previousUrl
            JuggSettings.serverExpireTimeMill = previousExpiry
        }
    }
}
