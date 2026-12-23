package com.aichat.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.AppThemeId
import com.aichat.app.data.MessageEntity
import com.aichat.app.data.MessageKind
import com.aichat.app.data.MessageVersionEntity
import com.aichat.app.data.MessageVersionSource
import com.aichat.app.data.MessageVersionStatus
import com.aichat.app.ui.chat.MenuEntryUi
import com.aichat.app.ui.chat.MessageActionContext
import com.aichat.app.ui.chat.SettingsEntryUi
import com.aichat.app.ui.design.AppTheme
import com.aichat.app.ui.design.LocalAppTheme
import com.aichat.app.ui.design.ThemeRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Core Section 9.2 acceptance test:
 * Inject ONE test-only action (`test.pin` / 「測試釘選」) and ONE test-only settings row
 * through the shared hooks and verify ALL SIX themes render and dispatch them accurately
 * with ZERO changes to `ui/themes/`.
 */
@RunWith(AndroidJUnit4::class)
class ThemeActionParityTest {
    @get:Rule
    val rule = createComposeRule()

    private fun aiMessage(id: String = "msg-target", versionId: String = "v2") = MessageEntity(
        id = id,
        conversationId = "conv-1",
        role = "assistant",
        content = "這是用來驗證六套主題共用選單的測試回覆。",
        currentVersionId = versionId,
        createdAt = 1_700_000_000_000L,
        sortOrder = 2L,
        kind = MessageKind.CHAT,
    )

    private fun versions(msgId: String = "msg-target") = listOf(
        MessageVersionEntity(
            id = "v1",
            messageId = msgId,
            versionNumber = 1,
            content = "第一版內容",
            source = MessageVersionSource.ORIGINAL,
            status = MessageVersionStatus.COMPLETE,
            createdAt = 1_700_000_000_000L,
        ),
        MessageVersionEntity(
            id = "v2",
            messageId = msgId,
            versionNumber = 2,
            content = "這是用來驗證六套主題共用選單的測試回覆。",
            source = MessageVersionSource.REGENERATED,
            status = MessageVersionStatus.COMPLETE,
            createdAt = 1_700_000_001_000L,
        ),
    )

    @Test
    fun injectedTestPinActionWorksAcrossAllSixThemes() {
        var currentTheme by mutableStateOf(AppThemeId.ORIGINAL)
        var probeEnabled by mutableStateOf(true)
        var probeVisible by mutableStateOf(true)
        val receivedCalls = mutableListOf<Pair<String, MessageActionContext>>()
        val targetMsg = aiMessage()
        val targetVersions = versions()

        rule.setContent {
            AppTheme(
                themeId = currentTheme,
                darkTheme = false,
                messageMenuDecorator = { _, entries ->
                    if (!probeVisible) entries
                    else entries + MenuEntryUi(
                        id = "test.pin",
                        label = "測試釘選",
                        shortLabel = "釘選",
                        icon = Icons.Default.PushPin,
                        enabled = probeEnabled,
                    )
                },
                extraMessageActionHandler = { actionId, ctx ->
                    receivedCalls.add(actionId to ctx)
                },
            ) {
                MessageBubble(
                    message = targetMsg,
                    versions = targetVersions,
                    generationContext = null,
                    language = AppLanguage.TRADITIONAL_CHINESE,
                    bubbleOpacity = 1f,
                    characterName = "雪兒",
                    characterSeed = "char-1",
                    isGenerating = false,
                    canContinue = true,
                    highlighted = false,
                    historyActionsEnabled = true,
                    actionsVisible = true,
                    onToggleActions = {},
                    onEdit = { _, _ -> },
                    onSelectVersion = { _, _ -> },
                    onGenerateAlternative = {},
                    onAiReplyFrom = {},
                    onEditAuthored = {},
                    onAnswerFrom = {},
                    onContinue = {},
                    onDelete = {},
                    onToggleExcluded = {},
                    branchId = "branch-main",
                )
            }
        }

        for (spec in ThemeRegistry.all) {
            receivedCalls.clear()
            rule.runOnIdle {
                currentTheme = spec.id
                probeEnabled = true
                probeVisible = true
            }
            rule.waitForIdle()

            // Open More menu and invoke injected test.pin
            rule.onNodeWithTag("msg-action-more").performScrollTo().performClick()
            rule.waitForIdle()
            rule.onNodeWithText("測試釘選").assertIsDisplayed().performClick()
            rule.waitForIdle()

            assertEquals("Theme ${spec.id} must dispatch exactly once", 1, receivedCalls.size)
            val (actionId, ctx) = receivedCalls.single()
            assertEquals("test.pin", actionId)
            assertEquals("conv-1", ctx.conversationId)
            assertEquals("branch-main", ctx.branchId)
            assertEquals("msg-target", ctx.messageId)
            assertEquals("v2", ctx.versionId)

            // Verify disabled state prevents dispatch
            receivedCalls.clear()
            rule.runOnIdle { probeEnabled = false }
            rule.waitForIdle()
            rule.onNodeWithTag("msg-action-more").performClick()
            rule.waitForIdle()
            rule.onNodeWithText("測試釘選").assertIsDisplayed().assertIsNotEnabled()
            assertTrue("Disabled probe must not dispatch on ${spec.id}", receivedCalls.isEmpty())

            // Verify hidden state removes item from menu
            rule.runOnIdle { probeVisible = false }
            rule.waitForIdle()
            assertTrue(
                "Hidden probe must not appear on ${spec.id}",
                rule.onAllNodes(hasText("測試釘選")).fetchSemanticsNodes().isEmpty(),
            )
        }
    }

    @Test
    fun injectedSettingsRowAppearsAcrossAllSixThemes() {
        var currentTheme by mutableStateOf(AppThemeId.ORIGINAL)
        var settingsClicks = 0

        rule.setContent {
            AppTheme(
                themeId = currentTheme,
                darkTheme = false,
                settingsExtraEntries = { lang ->
                    listOf(
                        SettingsEntryUi(
                            id = "test.shared_setting",
                            section = "測試分組",
                            title = "測試共用設定",
                            subtitle = "六套共用入口驗證",
                            icon = Icons.Default.PushPin,
                            onClick = { settingsClicks++ },
                        ),
                    )
                },
            ) {
                val theme = LocalAppTheme.current
                theme.settingsLayoutRenderer.Render(
                    language = AppLanguage.TRADITIONAL_CHINESE,
                    pendingLanguage = AppLanguage.TRADITIONAL_CHINESE,
                    onSelectPendingLanguage = {},
                    onApplyLanguage = {},
                    entries = listOf(
                        SettingsEntryUi(
                            id = "test.shared_setting",
                            section = "測試分組",
                            title = "測試共用設定",
                            subtitle = "六套共用入口驗證",
                            icon = Icons.Default.PushPin,
                            onClick = { settingsClicks++ },
                        ),
                    ),
                    footerNote = "Footer",
                )
            }
        }

        for (spec in ThemeRegistry.all) {
            settingsClicks = 0
            rule.runOnIdle { currentTheme = spec.id }
            rule.waitForIdle()
            rule.onNodeWithTag("settings-entry-test.shared_setting").performScrollTo().performClick()
            assertEquals("Settings entry must fire on ${spec.id}", 1, settingsClicks)
        }
    }
}
