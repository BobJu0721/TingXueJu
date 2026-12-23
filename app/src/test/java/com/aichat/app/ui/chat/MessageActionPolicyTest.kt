package com.aichat.app.ui.chat

import com.aichat.app.data.MessageKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageActionPolicyTest {
    private fun baseInput(
        kind: MessageKind = MessageKind.CHAT,
        role: String = "assistant",
        hasContent: Boolean = true,
        hasReasoning: Boolean = false,
        excluded: Boolean = false,
        deleted: Boolean = false,
        isAiReply: Boolean = (kind == MessageKind.CHAT && role == "assistant"),
        isLastModelVisible: Boolean = true,
        historyActionsEnabled: Boolean = true,
        versionCount: Int = 1,
        currentVersionIndex: Int = 0,
    ) = MessageActionInput(
        kind = kind,
        role = role,
        hasContent = hasContent,
        hasReasoning = hasReasoning,
        excluded = excluded,
        deleted = deleted,
        isAiReply = isAiReply,
        isLastModelVisible = isLastModelVisible,
        historyActionsEnabled = historyActionsEnabled,
        versionCount = versionCount,
        currentVersionIndex = currentVersionIndex,
    )

    @Test
    fun privateNoteHidesRefreshContinueAndToggleExcluded() {
        val plan = buildMessageActionPlan(baseInput(kind = MessageKind.PRIVATE_NOTE, role = "user", isAiReply = false))
        assertEquals(RefreshActionKind.NONE, plan.refreshKind)
        assertFalse(plan.primaryActions.any { it.id == ChatActionIds.REFRESH })
        assertFalse(plan.moreActions.any { it.id == ChatActionIds.CONTINUE })
        assertFalse(plan.moreActions.any { it.id == ChatActionIds.TOGGLE_EXCLUDED })
        assertTrue(plan.moreActions.any { it.id == ChatActionIds.DELETE && it.destructive })
        assertFalse(plan.showMetricsAndBadge)
    }

    @Test
    fun userMessageUsesResendAndHidesContinue() {
        val plan = buildMessageActionPlan(baseInput(kind = MessageKind.CHAT, role = "user", isAiReply = false))
        assertEquals(RefreshActionKind.RESEND_USER, plan.refreshKind)
        assertFalse(plan.moreActions.any { it.id == ChatActionIds.CONTINUE })
        assertTrue(plan.moreActions.any { it.id == ChatActionIds.TOGGLE_EXCLUDED })
    }

    @Test
    fun narrationAndAuthoredUseAiReplyFrom() {
        listOf(MessageKind.NARRATION, MessageKind.AUTHORED_CHARACTER).forEach { kind ->
            val plan = buildMessageActionPlan(baseInput(kind = kind, role = "assistant", isAiReply = false))
            assertEquals(RefreshActionKind.AI_REPLY_FROM, plan.refreshKind)
            assertFalse(plan.moreActions.any { it.id == ChatActionIds.CONTINUE })
            assertTrue(plan.moreActions.any { it.id == ChatActionIds.TOGGLE_EXCLUDED })
            assertFalse(plan.showMetricsAndBadge)
        }
    }

    @Test
    fun lastAiReplyAllowsContinueOnlyWhenEnabledAndNotExcluded() {
        val active = buildMessageActionPlan(baseInput(isAiReply = true, isLastModelVisible = true, excluded = false))
        assertTrue(active.moreActions.any { it.id == ChatActionIds.CONTINUE && it.enabled })

        val excluded = buildMessageActionPlan(baseInput(isAiReply = true, isLastModelVisible = true, excluded = true))
        assertTrue(excluded.moreActions.any { it.id == ChatActionIds.CONTINUE && !it.enabled })
        assertTrue(excluded.primaryActions.any { it.id == ChatActionIds.REFRESH && !it.enabled })

        val notLast = buildMessageActionPlan(baseInput(isAiReply = true, isLastModelVisible = false))
        assertFalse(notLast.moreActions.any { it.id == ChatActionIds.CONTINUE })
    }

    @Test
    fun reasoningOnlyMessageIsExpandableWithCopyDisabled() {
        val plan = buildMessageActionPlan(baseInput(hasContent = false, hasReasoning = true))
        assertTrue(plan.canExpandActions)
        assertTrue(plan.canCopyReasoning)
        assertTrue(plan.primaryActions.any { it.id == ChatActionIds.COPY && !it.enabled })
        assertTrue(plan.primaryActions.any { it.id == ChatActionIds.EDIT && !it.enabled })
    }

    @Test
    fun busyDisablesMutatingActionsAndVersionButtons() {
        val plan = buildMessageActionPlan(baseInput(historyActionsEnabled = false, versionCount = 3, currentVersionIndex = 1))
        assertTrue(plan.primaryActions.first { it.id == ChatActionIds.COPY }.enabled)
        assertFalse(plan.primaryActions.first { it.id == ChatActionIds.EDIT }.enabled)
        assertFalse(plan.primaryActions.first { it.id == ChatActionIds.REFRESH }.enabled)
        assertFalse(plan.canSelectPrevVersion)
        assertFalse(plan.canSelectNextVersion)
    }

    @Test
    fun versionPagerBoundariesAreExact() {
        val first = buildMessageActionPlan(baseInput(versionCount = 2, currentVersionIndex = 0))
        assertTrue(first.showVersionPager)
        assertFalse(first.canSelectPrevVersion)
        assertTrue(first.canSelectNextVersion)

        val last = buildMessageActionPlan(baseInput(versionCount = 2, currentVersionIndex = 1))
        assertTrue(last.canSelectPrevVersion)
        assertFalse(last.canSelectNextVersion)
    }

    @Test
    fun dispatcherGuardsDisabledExtraAction() {
        var extraCalls = 0
        val ctx = MessageActionContext("c1", "b1", "m1", "v1", MessageKind.CHAT, "assistant", false, true)
        val plan = buildMessageActionPlan(baseInput())
        val disabledDecorator = listOf(MenuEntryUi("test.pin", "測試釘選", enabled = false))
        val dispatcher = MessageActionDispatcher(
            context = ctx,
            plan = plan,
            moreEntries = disabledDecorator,
            onCopyContent = {},
            onStartEdit = {},
            onEditAuthored = {},
            onGenerateAlternative = {},
            onAiReplyFrom = {},
            onAnswerFrom = {},
            onContinue = {},
            onToggleExcluded = {},
            onDelete = {},
            onExtraAction = { _, _ -> extraCalls++ },
        )
        assertFalse(dispatcher.dispatch("test.pin"))
        assertEquals(0, extraCalls)
    }
}
