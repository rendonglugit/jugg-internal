package com.sickworm.intellij.jugg.privacy

import com.intellij.openapi.diagnostic.Logger
import com.sickworm.intellij.jugg.compiler.manifest.XmlParser
import com.sickworm.intellij.jugg.compiler.compose.ComposeValueResourceConverter
import com.sickworm.intellij.jugg.compiler.overlay.RPackageReader
import com.sickworm.intellij.jugg.gradle.script.InitScriptManifestXmlHelper
import com.sun.net.httpserver.HttpServer
import org.junit.Test
import org.mockito.Mockito
import org.xml.sax.SAXException
import java.net.InetSocketAddress
import java.nio.file.Files
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocalXmlSecurityTest {

    @Test
    fun `rejects local entities and external DTD before any HTTP request`() {
        val dir = Files.createTempDirectory("jugg-xml-security").toFile()
        val marker = dir.resolve("marker.txt").apply { writeText("JUGG_LOCAL_MARKER") }
        val calls = AtomicInteger()
        val sink = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        sink.createContext("/") { exchange ->
            calls.incrementAndGet()
            val response = "<!ENTITY marker 'synthetic'>".toByteArray()
            exchange.sendResponseHeaders(200, response.size.toLong())
            exchange.responseBody.use { it.write(response) }
        }
        sink.start()
        try {
            val inputs = listOf(
                "<!DOCTYPE manifest [<!ENTITY marker SYSTEM '${marker.toURI()}'>]><manifest>&marker;</manifest>",
                "<!DOCTYPE manifest SYSTEM 'http://127.0.0.1:${sink.address.port}/external.dtd'><manifest>&marker;</manifest>",
                "<!DOCTYPE manifest [<!ENTITY marker 'local'>]><manifest>&marker;</manifest>",
                "<manifest xmlns:xi='http://www.w3.org/2001/XInclude'><xi:include href='${marker.toURI()}' parse='text'/></manifest>",
                "<manifest xmlns:xsi='http://www.w3.org/2001/XMLSchema-instance' xsi:noNamespaceSchemaLocation='http://127.0.0.1:${sink.address.port}/schema.xsd'/>",
            )
            for (xml in inputs) {
                val file = dir.resolve("AndroidManifest.xml").apply { writeText(xml) }
                assertFailsWith<SAXException> { XmlParser().parse(file) }
                assertFailsWith<SAXException> { XmlParser().parse(xml) }
                assertFailsWith<SAXException> {
                    RPackageReader(file, Mockito.mock(Logger::class.java)).readPackageName()
                }
                assertFailsWith<SAXException> {
                    InitScriptManifestXmlHelper(file).replaceApplication("new.App", "raw", "new.Factory", "rawFactory")
                }
                assertEquals(xml, file.readText(), "Rejected init-script input must not be rewritten")
            }
            val values = dir.resolve("strings.xml").apply {
                writeText("<!DOCTYPE resources [<!ENTITY marker SYSTEM '${marker.toURI()}'>]><resources><string name='test'>&marker;</string></resources>")
            }
            val output = dir.resolve("strings.cvr")
            assertFailsWith<IllegalArgumentException> { ComposeValueResourceConverter().convert(values, output) }
            assertFalse(output.exists())
            assertEquals(0, calls.get(), "Rejected inputs must make no external HTTP requests")
        } finally {
            sink.stop(0)
            dir.deleteRecursively()
        }
    }

    @Test
    fun `preserves valid Android manifest parsing and serialization`() {
        val xml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example"><application android:label="A &amp; B"/></manifest>"""
        val dir = Files.createTempDirectory("jugg-valid-manifest").toFile()
        try {
            val file = dir.resolve("AndroidManifest.xml").apply { writeText(xml) }
            assertEquals("com.example", RPackageReader(file, Mockito.mock(Logger::class.java)).readPackageName())
            val parsed = XmlParser().parse(file)
            assertEquals("A & B", parsed.node.getElementsByTagName("application").item(0).attributes.getNamedItem("android:label").nodeValue)
            assertTrue(parsed.printXml().contains("A &amp; B"))
            InitScriptManifestXmlHelper(file).replaceApplication("new.App", "raw", "new.Factory", "rawFactory")
            assertTrue(file.readText().contains("android:name=\"new.App\""))
        } finally {
            dir.deleteRecursively()
        }
    }
}
