package com.aichat.app

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import com.aichat.app.data.ProfileType
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

private const val MAX_FILE_BYTES = 2_000_000
const val IMPORT_CHUNK_SIZE = 12_000
const val MAX_IMPORT_TEXT = 200_000

data class ImportedDocument(
    val name: String,
    val text: String,
)

data class ProfileDraft(
    val id: String? = null,
    val type: ProfileType,
    val name: String = "",
    val summary: String = "",
    val personality: String = "",
    val background: String = "",
    val exampleDialogue: String = "",
    val greeting: String = "",
    val alternateGreetings: List<String> = emptyList(),
    val extraInstructions: String = "",
)

data class WorldEntryDraft(
    val title: String = "",
    val keywords: List<String> = emptyList(),
    val content: String = "",
    val alwaysInclude: Boolean = false,
)

data class WorldSetDraft(
    val name: String = "",
    val overview: String = "",
    val entries: List<WorldEntryDraft> = emptyList(),
)

fun readImportedDocument(context: Context, uri: Uri): ImportedDocument {
    val resolver = context.contentResolver
    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    } ?: "匯入文件"
    val bytes = resolver.openInputStream(uri)?.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            require(total <= MAX_FILE_BYTES) { "文件過大，請使用小於 2 MB 的檔案。" }
            output.write(buffer, 0, read)
        }
        output.toByteArray()
    } ?: error("無法開啟文件。")
    val text = when {
        name.endsWith(".docx", ignoreCase = true) -> extractDocxText(bytes)
        name.endsWith(".txt", ignoreCase = true) || name.endsWith(".json", ignoreCase = true) ->
            bytes.toString(Charsets.UTF_8)
        else -> error("只支援 TXT、JSON 與 DOCX 文件。")
    }.trim()
    require(text.isNotBlank()) { "文件沒有可用文字。" }
    require(text.length <= MAX_IMPORT_TEXT) { "文件文字過長，請縮短至 20 萬字元內。" }
    return ImportedDocument(name, text)
}

internal fun <T> readDocxBody(
    bytes: ByteArray, xmlLimit: Long = 8L * 1024 * 1024, totalLimit: Long = 32L * 1024 * 1024,
    entryLimit: Int = 1024, parse: (java.io.InputStream) -> T,
): T = ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
    var total = 0L
    val buffer = ByteArray(8192)
    repeat(entryLimit) {
        val entry = zip.nextEntry ?: error("DOCX 文件缺少正文。")
        val body = entry.name == "word/document.xml"
        var count = 0L
        val bounded = object : java.io.InputStream() {
            private val single = ByteArray(1)
            override fun read(): Int = if (read(single, 0, 1) < 0) -1 else single[0].toInt() and 255
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                val n = zip.read(b, off, len.coerceAtMost(buffer.size))
                if (n > 0) {
                    total += n
                    count += n
                    require(total <= totalLimit && (!body || count <= xmlLimit)) { "DOCX 解壓後過大。" }
                }
                return n
            }
        }
        // Drain through the counter, including skipped files and the parser's unread tail.
        val result = if (body) parse(bounded) else null
        while (bounded.read(buffer) >= 0) Unit
        if (body) return@use checkNotNull(result)
    }
    error("DOCX 項目過多。")
}

internal fun extractDocxText(bytes: ByteArray): String = readDocxBody(bytes) { input ->
    val parser = Xml.newPullParser().apply {
        setFeature(XmlPullParser.FEATURE_PROCESS_DOCDECL, false)
        setInput(input, "UTF-8")
    }
    buildString {
        var documentStarted = false
        var documentEnded = false
        var inText = false
        var lastNonWhitespace = 0
        while (true) {
            when (parser.nextToken()) {
                XmlPullParser.END_DOCUMENT -> break
                XmlPullParser.DOCDECL -> error("DOCX 不支援文件類型宣告。")
                XmlPullParser.START_TAG -> {
                    if (parser.depth == 1) {
                        require(!documentStarted && parser.name == "document") { "DOCX 正文格式錯誤。" }
                        documentStarted = true
                    }
                    inText = parser.name == "t"
                }
                XmlPullParser.TEXT, XmlPullParser.CDSECT, XmlPullParser.ENTITY_REF -> if (inText) {
                    val value = requireNotNull(parser.text)
                    append(if (isEmpty()) value.trimStart() else value)
                    val last = value.indexOfLast { !it.isWhitespace() }
                    if (last >= 0) lastNonWhitespace = length - (value.lastIndex - last)
                    require(lastNonWhitespace <= MAX_IMPORT_TEXT) { "文件文字過長，請縮短至 20 萬字元內。" }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.depth == 1 && parser.name == "document") documentEnded = true
                    inText = false
                    if (isNotEmpty() && (parser.name == "p" || parser.name == "tr")) appendLine()
                }
            }
        }
        require(documentStarted && documentEnded) { "DOCX 正文不完整。" }
        setLength(lastNonWhitespace)
    }
}

fun profileDraftFromOwnJson(text: String, type: ProfileType): ProfileDraft? = runCatching {
    val json = JSONObject(text)
    if (!json.has("name") || !listOf("summary", "personality", "background", "exampleDialogue", "greeting")
            .any(json::has)
    ) return@runCatching null
    ProfileDraft(
        type = type,
        name = json.optString("name"),
        summary = json.optString("summary"),
        personality = json.optString("personality"),
        background = json.optString("background"),
        exampleDialogue = json.optString("exampleDialogue"),
        greeting = json.optString("greeting"),
        alternateGreetings = json.optJSONArray("alternateGreetings").strings(),
        extraInstructions = json.optString("extraInstructions"),
    )
}.getOrNull()

fun parseAiProfileDraft(text: String, type: ProfileType): ProfileDraft {
    val json = JSONObject(extractJsonObject(text))
    return ProfileDraft(
        type = type,
        name = json.optString("name"),
        summary = json.optString("summary"),
        personality = json.optString("personality"),
        background = json.optString("background"),
        exampleDialogue = json.optString("exampleDialogue"),
        greeting = json.optString("greeting"),
        alternateGreetings = json.optJSONArray("alternateGreetings").strings(),
        extraInstructions = json.optString("extraInstructions"),
    )
}

fun parseAiWorldSetDraft(text: String): WorldSetDraft {
    val json = JSONObject(extractJsonObject(text))
    val entries = json.optJSONArray("entries") ?: JSONArray()
    return WorldSetDraft(
        name = json.optString("name", "匯入的世界設定"),
        overview = json.optString("overview"),
        entries = buildList {
            for (index in 0 until entries.length()) {
                val entry = entries.optJSONObject(index) ?: continue
                add(
                    WorldEntryDraft(
                        title = entry.optString("title"),
                        keywords = entry.optJSONArray("keywords").strings(),
                        content = entry.optString("content"),
                        alwaysInclude = entry.optBoolean("alwaysInclude"),
                    ),
                )
            }
        }.filter { it.title.isNotBlank() && it.content.isNotBlank() },
    )
}

private fun JSONArray?.strings(): List<String> {
    if (this == null) return emptyList()
    return buildList {
        for (index in 0 until length()) optString(index).trim().takeIf { it.isNotBlank() }?.let(::add)
    }
}

private fun extractJsonObject(text: String): String {
    val start = text.indexOf('{')
    val end = text.lastIndexOf('}')
    require(start >= 0 && end > start) { "AI 沒有回傳可讀取的 JSON。" }
    return text.substring(start, end + 1)
}
