package com.aichat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.ChatViewModel
import com.aichat.app.pick
import com.aichat.app.data.*
import com.aichat.app.ui.theme.Hearth

@Composable
internal fun ChatStoryScreen(vm: ChatViewModel, language: AppLanguage, onBack: () -> Unit) {
    val original = rememberSettingsSnapshot(vm, "story")
    val saving by vm.isSavingChatInfo.collectAsStateWithLifecycle()
    val busy = modelWorkBusy(vm)
    val personas by vm.personas.collectAsStateWithLifecycle()
    val sets by vm.worldSets.collectAsStateWithLifecycle()
    val counts by vm.worldEntryCounts.collectAsStateWithLifecycle()
    if (original == null) {
        ChatSettingsPage(language.pick("劇情設定", "剧情设置"), language, onBack) { SettingsUnavailable(vm, language) }
        return
    }
    var text by rememberSaveable(original.conversationId, original.branchId) { mutableStateOf(original.story.sceneNote.text) }
    var enabled by rememberSaveable(original.conversationId, original.branchId) { mutableStateOf(original.story.sceneNote.enabled) }
    var persona by rememberSaveable(original.conversationId, original.branchId) { mutableStateOf(original.story.personaId) }
    var selectedSets by rememberSaveable(original.conversationId, original.branchId,
        stateSaver = listSaver<List<String>, String>(save = { it }, restore = { it.toList() })) { mutableStateOf(original.story.worldSetIds.toList()) }
    val draft = StorySettings(SceneNote(text, enabled), persona, selectedSets.toSet())
    ChatSettingsPage(language.pick("劇情設定", "剧情设置"), language, onBack,
        dirty = draft != original.story, saving = saving, busy = busy,
        onSave = { vm.saveStorySettings(original, draft, onBack) }) {
        SettingTile(language.pick("本場劇情提示", "本场剧情提示")) {
            Row(
                Modifier.fillMaxWidth().clip(Hearth.BlockShape).background(MaterialTheme.colorScheme.surfaceVariant)
                    .heightIn(min = 60.dp).padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HText(language.pick("啟用本場劇情提示", "启用本场剧情提示"), 16, Modifier.weight(1f))
                Switch(enabled, { enabled = it }, enabled = !saving, modifier = Modifier.semantics {
                    contentDescription = language.pick("啟用本場劇情提示", "启用本场剧情提示")
                }, colors = hearthSwitchColors())
            }
            OutlinedTextField(text, { text = it }, Modifier.fillMaxWidth().heightIn(max = 260.dp), enabled = !saving,
                label = { Text(language.pick("劇情提示內容", "剧情提示内容")) }, minLines = 5, maxLines = 10,
                placeholder = { Text(language.pick("可填寫目前場景、接下來的劇情方向或敘事要求。", "可填写目前场景、接下来的剧情方向或叙事要求。")) },
                shape = appFieldShape(), colors = appFieldColors())
            SettingNote(language.pick("僅套用於目前分支。啟用後，每次生成都會附加；建議保持精簡。", "仅应用于当前分支。启用后，每次生成都会附加；建议保持精简。"))
        }
        SettingTile(language.pick("我的身分（Persona）", "我的身份（Persona）")) {
            SettingNote(language.pick("Persona 與世界設定由目前聊天室所有分支共用。", "Persona 与世界设定由当前聊天室所有分支共用。"))
            (listOf<ProfileEntity?>(null) + personas).chunked(2).forEach { row ->
                ChoiceRow(row.size) { column, cell ->
                    val profile = row[column]
                    ChoiceTile(persona == profile?.id, profile?.name ?: language.pick("不指定 Persona", "不指定 Persona"),
                        profile?.summary?.ifBlank { null }, cell, enabled = !saving,
                        container = MaterialTheme.colorScheme.surfaceVariant) { if (!saving) persona = profile?.id }
                }
            }
            if (persona != null && personas.none { it.id == persona }) SettingNote(language.pick("所選 Persona 已不存在，請重新選擇。", "所选 Persona 已不存在，请重新选择。"), error = true)
        }
        SettingTile(language.pick("使用的世界設定", "使用的世界设定")) {
        sets.chunked(2).forEach { row ->
            ChoiceRow(row.size) { column, cell ->
                val set = row[column]
                ChoiceTile(set.id in selectedSets, set.name,
                    language.pick("${counts.firstOrNull { it.worldSetId == set.id }?.count ?: 0} 條目", "${counts.firstOrNull { it.worldSetId == set.id }?.count ?: 0} 条目"),
                    cell, multi = true, enabled = !saving, container = MaterialTheme.colorScheme.surfaceVariant) {
                    if (!saving) selectedSets = selectedSets.toMutableSet().apply { if (!add(set.id)) remove(set.id) }.toList()
                }
            }
        }
        if (sets.isEmpty()) SettingNote(language.pick("尚無世界設定集。", "尚无世界设定集。"))
        if (selectedSets.any { id -> sets.none { it.id == id } }) {
            SettingNote(language.pick("所選世界設定已不存在。", "所选世界设定已不存在。"), error = true)
            SecondaryAction(language.pick("移除已刪除的選擇", "移除已删除的选择"),
                { selectedSets = selectedSets.filter { id -> sets.any { it.id == id } } }, Modifier.fillMaxWidth(), enabled = !saving)
        }
        }
    }
}
