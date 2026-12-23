package com.aichat.app.ui.chat

import com.aichat.app.data.MessageKind

/**
 * Shared dispatcher mapping stable action IDs to existing callbacks.
 * Validates the target snapshot and enabled flag before firing so stale menus
 * cannot mutate the wrong conversation, branch, or version.
 */
class MessageActionDispatcher(
    private val context: MessageActionContext,
    private val plan: MessageActionPlan,
    private val moreEntries: List<MenuEntryUi>,
    private val onCopyContent: () -> Unit,
    private val onStartEdit: () -> Unit,
    private val onEditAuthored: (String) -> Unit,
    private val onGenerateAlternative: (String) -> Unit,
    private val onAiReplyFrom: (String) -> Unit,
    private val onAnswerFrom: (String) -> Unit,
    private val onContinue: (String) -> Unit,
    private val onToggleExcluded: (String) -> Unit,
    private val onDelete: (String) -> Unit,
    private val onExtraAction: MessageExtraActionHandler? = null,
) {
    fun dispatch(actionId: String): Boolean {
        val primary = plan.primaryActions.firstOrNull { it.id == actionId }
        if (primary != null) {
            if (!primary.enabled) return false
            return when (actionId) {
                ChatActionIds.COPY -> {
                    onCopyContent()
                    true
                }
                ChatActionIds.EDIT -> {
                    if (context.kind == MessageKind.AUTHORED_CHARACTER) {
                        onEditAuthored(context.messageId)
                    } else {
                        onStartEdit()
                    }
                    true
                }
                ChatActionIds.REFRESH -> {
                    when (plan.refreshKind) {
                        RefreshActionKind.AI_REPLY_FROM -> onAiReplyFrom(context.messageId)
                        RefreshActionKind.RESEND_USER -> onAnswerFrom(context.messageId)
                        RefreshActionKind.GENERATE_ALTERNATIVE -> onGenerateAlternative(context.messageId)
                        RefreshActionKind.NONE -> return false
                    }
                    true
                }
                else -> false
            }
        }

        val entry = moreEntries.firstOrNull { it.id == actionId } ?: return false
        if (!entry.enabled) return false

        return when (actionId) {
            ChatActionIds.CONTINUE -> {
                onContinue(context.messageId)
                true
            }
            ChatActionIds.TOGGLE_EXCLUDED -> {
                onToggleExcluded(context.messageId)
                true
            }
            ChatActionIds.DELETE -> {
                onDelete(context.messageId)
                true
            }
            else -> {
                val handler = onExtraAction ?: return false
                handler(actionId, context)
                true
            }
        }
    }
}
