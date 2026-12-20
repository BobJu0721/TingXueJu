package com.aichat.app.domain

import com.aichat.app.IMPORT_CHUNK_SIZE
import com.aichat.app.ManualSummaryMode
import com.aichat.app.conversationSummaryPlan
import com.aichat.app.data.AppSettings
import com.aichat.app.data.ConversationEntity
import com.aichat.app.data.ConversationRepository
import com.aichat.app.data.MessageEntity
import com.aichat.app.mergeSummaryInstruction
import com.aichat.app.network.AiApiClient
import com.aichat.app.network.ApiChatMessage
import com.aichat.app.pick
import com.aichat.app.summarizeSystemInstruction
import java.io.IOException
import com.aichat.app.data.isModelVisible
import com.aichat.app.data.promptRole
import com.aichat.app.data.toPromptContent

class SummarizeConversationUseCase(
    private val conversationRepository: ConversationRepository,
    private val api: AiApiClient,
) {
    suspend operator fun invoke(
        conversationId: String,
        settings: AppSettings,
        key: String,
        keepRecentMessages: Int,
        mode: ManualSummaryMode,
        eligibleHistory: List<MessageEntity>? = null,
        persist: Boolean = true,
        expectedRevision: Long? = null,
        expectedBranch: com.aichat.app.data.ConversationBranchEntity? = null,
    ): ConversationEntity? {
        val snapshot = conversationRepository.getGenerationSnapshot(conversationId) ?: return null
        val conversation = snapshot.conversation
        check(expectedRevision == null || conversation.historyRevision == expectedRevision)
        check(expectedBranch == null || snapshot.branch == expectedBranch)
        val history = (eligibleHistory ?: snapshot.messages)
            .filter { it.isModelVisible }
        val plan = conversationSummaryPlan(conversation, history, keepRecentMessages, mode)
        val older = plan.messagesToSummarize
        if (older.isEmpty()) {
            throw IOException(settings.language.pick(
                "\u76ee\u524d\u6c92\u6709\u8db3\u5920\u7684\u8f03\u65e9\u8a0a\u606f\u53ef\u4ee5\u6458\u8981\u3002",
                "\u76ee\u524d\u6ca1\u6709\u8db3\u591f\u7684\u8f83\u65e9\u6d88\u606f\u53ef\u4ee5\u6458\u8981\u3002",
            ))
        }
        val summaries = summaryChunks(plan.existingSummary, older).map { chunk ->
            api.completeChat(settings, key, listOf(
                ApiChatMessage("system", settings.language.summarizeSystemInstruction()),
                ApiChatMessage("user", chunk),
            ))
        }
        val summary = if (summaries.size == 1) summaries.single() else api.completeChat(settings, key, listOf(
            ApiChatMessage("system", settings.language.mergeSummaryInstruction()),
            ApiChatMessage("user", summaries.joinToString("\n\n")),
        ))
        val updated = conversation.copy(
            summary = summary.trim(),
            summaryThroughAt = plan.summaryThroughAt,
            summaryThroughOrder = plan.summaryThroughOrder,
        )
        // 摘要只寫進目前路線；其他路線的摘要與裁切狀態不受影響。
        if (persist) {
            check(conversationRepository.saveBranchSummary(conversationId, snapshot.branch.id,
                conversation.historyRevision, updated.summary, plan.summaryThroughOrder)) {
                settings.language.pick("對話或分支已變更，原摘要保留；請重新壓縮。", "对话或分支已变更，原摘要保留；请重新压缩。")
            }
        }
        return updated
    }
}

internal fun summaryChunks(previous: String, messages: List<MessageEntity>, limit: Int = IMPORT_CHUNK_SIZE): List<String> = buildList {
    val buffer = StringBuilder()
    fun flush() {
        if (buffer.isNotEmpty()) add(buffer.toString())
        buffer.clear()
    }
    fun appendRecord(prefix: String, body: String) {
        val capacity = limit - prefix.length
        require(capacity >= 2)
        var offset = 0
        while (offset < body.length) {
            var end = minOf(body.length, offset + capacity)
            if (end < body.length && body[end - 1].isHighSurrogate()) end--
            if (buffer.length + 1 + prefix.length + end - offset > limit) flush()
            if (buffer.isNotEmpty()) buffer.appendLine()
            buffer.append(prefix).append(body, offset, end)
            offset = end
        }
    }
    if (previous.isNotBlank()) appendRecord("既有摘要：\n", previous)
    messages.filter { it.isModelVisible }.forEach {
        appendRecord("${it.promptRole()}: " + it.toPromptContent().removeSuffix(it.content), it.content)
    }
    flush()
}
