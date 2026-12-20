package com.aichat.app

import com.aichat.app.data.ProfileType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentImportTest {
    @Test fun actualInflatedBytesAreBoundedEvenWhenSkippingEntries() {
        val bytes = java.io.ByteArrayOutputStream()
        java.util.zip.ZipOutputStream(bytes).use { zip ->
            for (name in listOf("skip", "word/document.xml")) {
                zip.putNextEntry(java.util.zip.ZipEntry(name))
                zip.write(ByteArray(32))
                zip.closeEntry()
            }
        }
        fun read(xml: Long, total: Long, count: Int) =
            readDocxBody(bytes.toByteArray(), xml, total, count) { it.readBytes().size }
        org.junit.Assert.assertEquals(32, read(32, 64, 2))
        org.junit.Assert.assertTrue(runCatching { read(31, 64, 2) }.isFailure)
        org.junit.Assert.assertTrue(runCatching { read(32, 63, 2) }.isFailure)
        org.junit.Assert.assertTrue(runCatching { read(32, 64, 1) }.isFailure)
    }

    @Test
    fun ownJsonFillsProfileWithoutAi() {
        val draft = profileDraftFromOwnJson(
            """{"name":"旅人","summary":"正在尋找遺跡","personality":"冷靜","alternateGreetings":["你好"]}""",
            ProfileType.CHARACTER,
        )!!

        assertEquals("旅人", draft.name)
        assertEquals("冷靜", draft.personality)
        assertEquals(listOf("你好"), draft.alternateGreetings)
    }

    @Test
    fun unknownJsonNeedsAiOrganization() {
        assertNull(profileDraftFromOwnJson("""{"random":"value"}""", ProfileType.PERSONA))
    }

    @Test
    fun aiWorldJsonParsesMultipleEntries() {
        val draft = parseAiWorldSetDraft(
            """{"name":"北境","entries":[{"title":"冰橋","keywords":["冰橋","河谷"],"content":"冬季可通行","alwaysInclude":false},{"title":"魔法","keywords":[],"content":"施法需要媒介","alwaysInclude":true}]}""",
        )

        assertEquals("北境", draft.name)
        assertEquals(2, draft.entries.size)
        assertEquals(listOf("冰橋", "河谷"), draft.entries.first().keywords)
        assertTrue(draft.entries.last().alwaysInclude)
    }
}
