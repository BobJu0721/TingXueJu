package com.aichat.app

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.*
import org.junit.Test

class DocxBodyTest {
    private fun doc(body: String): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use {
            it.putNextEntry(ZipEntry("word/document.xml"))
            it.write(body.toByteArray())
            it.closeEntry()
        }
        return out.toByteArray()
    }

    @Test fun paragraphsAndTablesAreReadWithoutAcceptingMalformedInput() {
        val xml = """<w:document xmlns:w="urn:word"><w:p><w:t>繁體&amp;简体</w:t></w:p><w:tr><w:t>B</w:t></w:tr></w:document>"""
        assertEquals("繁體&简体\nB", extractDocxText(doc(xml)))
        assertTrue(runCatching { extractDocxText(doc("<broken>")) }.isFailure)
        assertTrue(runCatching { extractDocxText(doc("<document><t>partial</t>")) }.isFailure)
        fun text(n: Int) = extractDocxText(doc("<document><t>  " + "x".repeat(n) + "  </t></document>"))
        assertEquals(MAX_IMPORT_TEXT, text(MAX_IMPORT_TEXT).length)
        assertTrue(runCatching { text(MAX_IMPORT_TEXT + 1) }.isFailure)
    }
}
