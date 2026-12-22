package com.aichat.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.ChatViewModel
import com.aichat.app.pick
import com.aichat.app.data.*
import com.aichat.app.ui.theme.Hearth

private val SnapshotSaver = listSaver<ChatSettingsSnapshot?, Any>(
    save = { if (it == null) emptyList() else listOf(it.conversationId, it.branchId, it.story.sceneNote.text, it.story.sceneNote.enabled,
        it.story.personaId.orEmpty(), ArrayList(it.story.worldSetIds), it.reply.preference.name,
        it.reply.maxTokens?.toString().orEmpty(), it.reply.field.name) },
    restore = {
        if (it.isEmpty()) null else {
            @Suppress("UNCHECKED_CAST")
            ChatSettingsSnapshot(it[0] as String, it[1] as String,
                StorySettings(SceneNote(it[2] as String, it[3] as Boolean), (it[4] as String).ifBlank { null },
                    (it[5] as ArrayList<String>).toSet()),
                ReplySettings(ReplyLengthPreference.valueOf(it[6] as String), (it[7] as String).toIntOrNull(),
                    TokenLimitField.valueOf(it[8] as String)))
        }
    },
)

@Composable
internal fun rememberSettingsSnapshot(vm: ChatViewModel, page: String): ChatSettingsSnapshot? {
    val id by vm.selectedConversationId.collectAsStateWithLifecycle()
    val loaded by vm.settingsSnapshot.collectAsStateWithLifecycle()
    val loadedToken by vm.settingsLoadToken.collectAsStateWithLifecycle()
    val token = remember { java.util.UUID.randomUUID().toString() }
    // The baseline is saveable too: rotation/process restoration must not silently replace a dirty draft's baseline.
    var original by rememberSaveable(page, stateSaver = SnapshotSaver) { mutableStateOf<ChatSettingsSnapshot?>(null) }
    LaunchedEffect(page) { id?.let { vm.loadChatSettings(it, token) } }
    LaunchedEffect(loaded, loadedToken) { if (original == null && loadedToken == token && loaded?.conversationId == id) original = loaded }
    return original
}

@Composable
internal fun ChatSettingsPage(
    title: String, language: AppLanguage, onBack: () -> Unit,
    dirty: Boolean = false, saving: Boolean = false,
    onSave: (() -> Unit)? = null, canSave: Boolean = true, busy: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    var discard by rememberSaveable { mutableStateOf(false) }
    val requestBack = { if (!saving) { if (dirty) discard = true else onBack() } }
    BackHandler(dirty || saving) { requestBack() }
    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(title, language, requestBack) },
        bottomBar = {
            if (onSave != null) Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).navigationBarsPadding().imePadding()
                    .padding(start = Hearth.Edge, end = Hearth.Edge, top = 8.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (busy) HText(language.pick("生成、摘要或代擬進行中，完成後才能儲存。", "生成、摘要或代拟进行中，完成后才能保存。"), 14,
                    Modifier.padding(horizontal = 4.dp), color = MaterialTheme.colorScheme.onBackground)
                PrimaryAction(if (saving) language.pick("儲存中…", "保存中…") else language.pick("儲存並返回", "保存并返回"), onSave,
                    Modifier.fillMaxWidth().heightIn(min = 60.dp), enabled = canSave && !saving && !busy)
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
            .padding(start = Hearth.Edge, end = Hearth.Edge, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(Hearth.Gap), content = content)
    }
    if (discard) AppDialog(
        onDismissRequest = { discard = false },
        title = language.pick("尚未儲存$title", "尚未保存$title"),
        confirmButton = { PrimaryAction(language.pick("繼續編輯", "继续编辑"), { discard = false }, Modifier.fillMaxWidth()) },
        dismissButton = { SecondaryAction(language.pick("捨棄變更", "舍弃更改"), { discard = false; onBack() }, Modifier.fillMaxWidth(), danger = true) },
    ) { HText(language.pick("返回會捨棄本頁變更。", "返回会舍弃本页更改。"), 16, weight = FontWeight.Medium) }
}

/** 設定頁的一塊磚：標題加內容。 */
@Composable
internal fun SettingTile(heading: String? = null, tone: Tone = plainTone(), content: @Composable ColumnScope.() -> Unit) {
    Tile(Modifier.fillMaxWidth(), tone, padding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (heading != null) SettingHeading(heading)
        content()
    }
}

/** 設定頁的補充說明。 */
@Composable
internal fun SettingNote(text: String, error: Boolean = false) = HText(
    text, 14, weight = if (error) FontWeight.Bold else FontWeight.Medium,
    color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
)

@Composable
internal fun SettingsUnavailable(vm: ChatViewModel, language: AppLanguage) {
    val error by vm.settingsLoadError.collectAsStateWithLifecycle()
    SettingTile {
        if (error == null) CircularProgressIndicator(Modifier.size(40.dp), strokeWidth = 5.dp) else SettingNote(error!!, error = true)
        SettingNote(language.pick("若聊天室已移除，請返回對話列表。", "若聊天室已移除，请返回对话列表。"))
    }
}

@Composable
internal fun SettingHeading(text: String) = HText(text, 20, weight = FontWeight.Black)

@Composable
internal fun modelWorkBusy(vm: ChatViewModel): Boolean {
    val streaming by vm.isStreaming.collectAsStateWithLifecycle()
    val summarizing by vm.isSummarizingConversation.collectAsStateWithLifecycle()
    val draft by vm.draftReply.collectAsStateWithLifecycle()
    return streaming || summarizing || draft?.generating == true
}
