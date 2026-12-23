package com.sickworm.intellij.jugg.compiler.manifest

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.xml.sax.ErrorHandler
import org.xml.sax.InputSource
import org.xml.sax.SAXException
import org.xml.sax.SAXParseException
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.StringReader
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.Transformer
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult


/**
 * XmlParser parses xml into structured models.
 */
class XmlParser {

    fun parse(xmlFile: File): XmlNode {
        // parse xml to node
        val doc = LocalXml.parse(xmlFile)
        doc.documentElement.normalize()
        return XmlNode(doc.documentElement)
    }

    fun parse(xmlContent: String): XmlNode {
        // parse xml to node
        val doc = LocalXml.parse(InputSource(StringReader(xmlContent)))
        doc.documentElement.normalize()
        return XmlNode(doc.documentElement)
    }
}

/**
 * XmlNode wraps a manifest XML element and helper operations for printing/querying.
 */
class XmlNode(
    val node: Element
) {

    val isEmpty: Boolean
        get() = node.childNodes.length == 0

    fun printXml(): String {
        val out = ByteArrayOutputStream()
        val tf = LocalXml.newTransformer()
        tf.setOutputProperty(OutputKeys.VERSION, "1.0")
        tf.setOutputProperty(OutputKeys.ENCODING, "UTF-8")
        tf.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no")
        tf.setOutputProperty(OutputKeys.INDENT, "yes")
        tf.transform(DOMSource(node), StreamResult(out))
        return out.toString("UTF-8")
            .lines()
            .filter { it.trim().isNotEmpty() }
            .joinToString("\n")
    }

    private fun indent(level: Int): String = " ".repeat(level * 2)
}


/**
 * Shared JDK-only XML boundary. This file also goes into the generated Gradle init script.
 * Never make parser security optional when a provider rejects a required feature.
 */
object LocalXml {
    // Older xml-apis on the compiler classpath lack the Java 9 factory methods
    // and JAXP 1.5 constants. Invoke the JDK default factory at runtime so the
    // build works with those API jars without permitting third-party providers.
    private const val ACCESS_EXTERNAL_DTD = "http://javax.xml.XMLConstants/property/accessExternalDTD"
    private const val ACCESS_EXTERNAL_SCHEMA = "http://javax.xml.XMLConstants/property/accessExternalSchema"
    private const val ACCESS_EXTERNAL_STYLESHEET = "http://javax.xml.XMLConstants/property/accessExternalStylesheet"

    private fun <T> defaultFactory(type: Class<T>): T =
        type.cast(type.getMethod("newDefaultInstance").invoke(null))

    fun parse(file: File, namespaceAware: Boolean = false): Document =
        file.inputStream().use { parse(InputSource(it), namespaceAware) }

    fun parse(source: InputSource, namespaceAware: Boolean = false): Document {
        val factory = defaultFactory(DocumentBuilderFactory::class.java).apply {
            isNamespaceAware = namespaceAware
            isValidating = false
            isXIncludeAware = false
            isExpandEntityReferences = false
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
            setAttribute(ACCESS_EXTERNAL_DTD, "")
            setAttribute(ACCESS_EXTERNAL_SCHEMA, "")
        }
        val builder = factory.newDocumentBuilder().apply {
            setEntityResolver { _, _ -> throw SAXException("External XML resources are disabled") }
            setErrorHandler(object : ErrorHandler {
                override fun warning(exception: SAXParseException) = throw exception
                override fun error(exception: SAXParseException) = throw exception
                override fun fatalError(exception: SAXParseException) = throw exception
            })
        }
        val document = builder.parse(source)
        rejectExternalReferences(document)
        return document
    }

    private fun rejectExternalReferences(document: Document) {
        val elements = document.getElementsByTagName("*")
        for (index in 0 until elements.length) {
            val element = elements.item(index) as Element
            val name = element.nodeName
            val namespace = element.namespaceURI ?: declaredNamespace(element, name)
            if (namespace == "http://www.w3.org/2001/XInclude") {
                throw SAXException("XInclude is disabled")
            }
            val attributes = element.attributes
            for (attributeIndex in 0 until attributes.length) {
                val attribute = attributes.item(attributeIndex)
                val qualified = attribute.nodeName
                val local = qualified.substringAfterLast(':')
                if (local != "schemaLocation" && local != "noNamespaceSchemaLocation") continue
                val attributeNamespace = attribute.namespaceURI
                    ?: if (qualified.contains(':')) declaredNamespace(element, qualified) else null
                if (attributeNamespace == XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI) {
                    throw SAXException("External XML schema references are disabled")
                }
            }
        }
    }

    // Resolve declarations in namespace-unaware mode without changing manifest diff behavior.
    private fun declaredNamespace(element: Element, qualifiedName: String): String? {
        val prefix = qualifiedName.substringBefore(':', "")
        val declaration = if (prefix.isEmpty()) "xmlns" else "xmlns:$prefix"
        var current: Element? = element
        while (current != null) {
            if (current.hasAttribute(declaration)) return current.getAttribute(declaration)
            current = current.parentNode as? Element
        }
        return null
    }

    fun newTransformer(): Transformer =
        defaultFactory(TransformerFactory::class.java).apply {
            setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
            setAttribute(ACCESS_EXTERNAL_DTD, "")
            setAttribute(ACCESS_EXTERNAL_STYLESHEET, "")
        }.newTransformer()
}
