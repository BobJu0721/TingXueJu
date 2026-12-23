package com.aichat.app.ui.chat

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.MessageKind
import com.aichat.app.pick

/**
 * Pure input to [buildMessageActionPlan].
 * Intentionally carries NO theme ID so business rules stay identical across all six UIs.
 */
data class MessageActionInput(
    val kind: MessageKind,
    val role: String,
    val hasContent: Boolean,
    val hasReasoning: Boolean,
    val excluded: Boolean,
    val deleted: Boolean,
    val isAiReply: Boolean,
    val isLastModelVisible: Boolean,
    val historyActionsEnabled: Boolean,
    val versionCount: Int,
    val currentVersionIndex: Int,
) {
    val isChatMessage: Boolean get() = kind == MessageKind.CHAT
    val isUserMessage: Boolean get() = isChatMessage && role == "user"
    val isPrivateNote: Boolean get() = kind == MessageKind.PRIVATE_NOTE
}

enum class RefreshActionKind {
    NONE,
    RESEND_USER,
    GENERATE_ALTERNATIVE,
    AI_REPLY_FROM,
}

data class MessageActionSpec(
    val id: String,
    val enabled: Boolean,
    val destructive: Boolean = false,
)

data class MessageActionPlan(
    val canExpandActions: Boolean,
    val primaryActions: List<MessageActionSpec>,
    val moreActions: List<MessageActionSpec>,
    val refreshKind: RefreshActionKind,
    val showVersionPager: Boolean,
    val canSelectPrevVersion: Boolean,
    val canSelectNextVersion: Boolean,
    val showMetricsAndBadge: Boolean,
    val canCopyReasoning: Boolean,
)

/**
 * Pure rule function extracted from v1.19 `ChatScreen.kt:419-440, 1045-1157`.
 */
fun buildMessageActionPlan(input: MessageActionInput): MessageActionPlan {
    val canExpand = input.hasContent || input.hasReasoning
    val canModify = input.historyActionsEnabled

    val refreshKind = when {
        input.isPrivateNote -> RefreshActionKind.NONE
        !input.isChatMessage -> RefreshActionKind.AI_REPLY_FROM
        input.isUserMessage -> RefreshActionKind.RESEND_USER
        else -> RefreshActionKind.GENERATE_ALTERNATIVE
    }

    val primary = buildList {
        add(MessageActionSpec(id = ChatActionIds.COPY, enabled = input.hasContent))
        add(MessageActionSpec(id = ChatActionIds.EDIT, enabled = canModify && input.hasContent))
        if (refreshKind != RefreshActionKind.NONE) {
            add(
                MessageActionSpec(
                    id = ChatActionIds.REFRESH,
                    enabled = canModify && !input.excluded && input.hasContent,
                ),
            )
        }
    }

    val canContinue = input.isAiReply && input.isLastModelVisible && input.hasContent
    val more = buildList {
        if (canContinue) {
            add(
                MessageActionSpec(
                    id = ChatActionIds.CONTINUE,
                    enabled = canModify && !input.excluded,
                ),
            )
        }
        if (!input.isPrivateNote) {
            add(
                MessageActionSpec(
                    id = ChatActionIds.TOGGLE_EXCLUDED,
                    enabled = canModify,
                ),
            )
        }
        add(
            MessageActionSpec(
                id = ChatActionIds.DELETE,
                enabled = canModify,
                destructive = true,
            ),
        )
    }

    val showVersionPager = input.versionCount > 1
    return MessageActionPlan(
        canExpandActions = canExpand,
        primaryActions = primary,
        moreActions = more,
        refreshKind = refreshKind,
        showVersionPager = showVersionPager,
        canSelectPrevVersion = showVersionPager && canModify && input.currentVersionIndex > 0,
        canSelectNextVersion = showVersionPager && canModify && input.currentVersionIndex < input.versionCount - 1,
        showMetricsAndBadge = input.isAiReply,
        canCopyReasoning = input.hasReasoning,
    )
}

/**
 * Converts pure [MessageActionSpec]s into localized presentation entries ready for any theme renderer.
 */
fun MessageActionSpec.toMenuEntryUi(
    plan: MessageActionPlan,
    excluded: Boolean,
    language: AppLanguage,
): MenuEntryUi = when (id) {
    ChatActionIds.COPY -> MenuEntryUi(
        id = id,
        label = language.pick("複製", "复制"),
        shortLabel = language.pick("複製", "复制"),
        icon = Icons.Default.ContentCopy,
        enabled = enabled,
    )
    ChatActionIds.EDIT -> MenuEntryUi(
        id = id,
        label = language.pick("編輯", "编辑"),
        shortLabel = language.pick("編輯", "编辑"),
        icon = Icons.Default.Edit,
        enabled = enabled,
    )
    ChatActionIds.REFRESH -> {
        val label = when (plan.refreshKind) {
            RefreshActionKind.AI_REPLY_FROM -> language.pick("讓 AI 接話", "让 AI 接话")
            RefreshActionKind.RESEND_USER -> language.pick("重新發送", "重新发送")
            RefreshActionKind.GENERATE_ALTERNATIVE -> language.pick("生成另一版", "生成另一版")
            RefreshActionKind.NONE -> ""
        }
        val short = when (plan.refreshKind) {
            RefreshActionKind.AI_REPLY_FROM -> language.pick("接話", "接话")
            RefreshActionKind.RESEND_USER -> language.pick("重發", "重发")
            RefreshActionKind.GENERATE_ALTERNATIVE -> language.pick("重寫", "重写")
            RefreshActionKind.NONE -> ""
        }
        MenuEntryUi(
            id = id,
            label = label,
            shortLabel = short,
            icon = Icons.Default.Refresh,
            enabled = enabled,
        )
    }
    ChatActionIds.CONTINUE -> MenuEntryUi(
        id = id,
        label = language.pick("續寫", "续写"),
        shortLabel = language.pick("續寫", "续写"),
        icon = Icons.Default.Add,
        enabled = enabled,
    )
    ChatActionIds.TOGGLE_EXCLUDED -> MenuEntryUi(
        id = id,
        label = if (excluded) {
            language.pick("恢復提供給 AI", "恢复提供给 AI")
        } else {
            language.pick("不提供給 AI", "不提供给 AI")
        },
        shortLabel = if (excluded) {
            language.pick("恢復", "恢复")
        } else {
            language.pick("排除", "排除")
        },
        icon = if (excluded) Icons.Default.Visibility else Icons.Default.VisibilityOff,
        enabled = enabled,
    )
    ChatActionIds.DELETE -> MenuEntryUi(
        id = id,
        label = language.pick("刪除訊息", "删除消息"),
        shortLabel = language.pick("刪除", "删除"),
        icon = Icons.Default.Delete,
        enabled = enabled,
        destructive = true,
    )
    else -> MenuEntryUi(
        id = id,
        label = id,
        shortLabel = id,
        icon = null,
        enabled = enabled,
        destructive = destructive,
    )
}
