package com.aichat.app.ui

import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.ChatViewModel
import com.aichat.app.pick
import com.aichat.app.data.*

internal fun validMaxTokens(text: String): Boolean = text.isBlank() || (text.all { it in '0'..'9' } && (text.toIntOrNull() ?: 0) > 0)

@Composable
internal fun ChatReplySettingsScreen(vm: ChatViewModel, language: AppLanguage, onBack: () -> Unit) {
    val original = rememberSettingsSnapshot(vm, "reply")
    val saving by vm.isSavingChatInfo.collectAsStateWithLifecycle()
    val busy = modelWorkBusy(vm)
    if (original == null) {
        ChatSettingsPage(language.pick("回覆設定", "回复设置"), language, onBack) { SettingsUnavailable(vm, language) }
        return
    }
    var preference by rememberSaveable(original.conversationId) { mutableStateOf(original.reply.preference) }
    var tokens by rememberSaveable(original.conversationId) { mutableStateOf(original.reply.maxTokens?.toString().orEmpty()) }
    var field by rememberSaveable(original.conversationId) { mutableStateOf(original.reply.field) }
    var advanced by rememberSaveable { mutableStateOf(false) }
    val valid = validMaxTokens(tokens)
    val dirty = preference != original.reply.preference || tokens != original.reply.maxTokens?.toString().orEmpty() || field != original.reply.field
    ChatSettingsPage(language.pick("回覆設定", "回复设置"), language, onBack, dirty, saving,
        onSave = { vm.saveReplySettings(original, ReplySettings(preference, tokens.toIntOrNull(), field), onBack) }, canSave = valid, busy = busy) {
        SettingHeading(language.pick("篇幅偏好", "篇幅偏好"))
        ChoiceTiles(ReplyLengthPreference.entries.map { it to replyLengthLabel(it, language) }, preference, !saving, columns = 2) { preference = it }
        IceGroup {
            OutlinedTextField(tokens, { tokens = it }, Modifier.fillMaxWidth(), enabled = !saving,
                label = { Text(language.pick("最大輸出 Token（選填）", "最大输出 Token（选填）")) },
                placeholder = { Text(language.pick("空白為不指定", "空白为不指定")) }, singleLine = true,
                shape = appFieldShape(), colors = appFieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), isError = !valid,
                supportingText = { if (!valid) Text(language.pick("請輸入正整數，或留白。", "请输入正整数，或留空。")) })
            SettingNote(language.pick("篇幅偏好用來引導回答長短；Token 上限限制輸出量，實際行為依模型與服務支援而定。", "篇幅偏好用来引导回答长短；Token 上限限制输出量，实际行为依模型与服务支持而定。"))
        }
        TextButton(onClick = { advanced = !advanced }, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(language.pick("進階設定", "进阶设置"))
            Icon(if (advanced) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null)
        }
        Unfold(advanced) { Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            SettingHeading(language.pick("Token 參數欄位", "Token 参数字段"))
            ChoiceTiles(TokenLimitField.entries.map { it to tokenFieldLabel(it, language) }, field, !saving, columns = 1) { field = it }
            SettingNote(if (field == TokenLimitField.AUTO) language.pick("由 App 依既有策略決定參數，不保證偵測所有服務。", "由 App 依现有策略决定参数，不保证检测所有服务。")
                else language.pick("強制使用所選欄位傳送上限；請依服務要求選用。", "强制使用所选字段发送上限；请依服务要求选用。"))
        } }
    }
}

/** 選項直接攤開成冰磚，一次點擊就選好，不必先開選單。 */
@Composable
private fun <T> ChoiceTiles(choices: List<Pair<T, String>>, selected: T, enabled: Boolean, columns: Int, onSelect: (T) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        choices.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (value, title) ->
                    val on = value == selected
                    val fill by animateColorAsState(if (on) colors.primary.copy(alpha = 0.11f) else icePanelColor(), tween(240), label = "fill")
                    Row(
                        Modifier
                            .weight(1f)
                            .icePanel(shape, fill)
                            .clip(shape)
                            .selectable(on, enabled = enabled, role = Role.RadioButton) { onSelect(value) }
                            .heightIn(min = 60.dp)
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = if (on) colors.primary else colors.onSurface)
                        AnimatedVisibility(on, enter = fadeIn(tween(200)) + scaleIn(tween(240), 0.6f), exit = fadeOut(tween(120))) {
                            Icon(Icons.Default.Check, null, Modifier.size(20.dp), tint = colors.primary)
                        }
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private fun replyLengthLabel(value: ReplyLengthPreference, language: AppLanguage) = when (value) {
    ReplyLengthPreference.DEFAULT -> language.pick("預設", "默认")
    ReplyLengthPreference.SHORT -> language.pick("簡短", "简短")
    ReplyLengthPreference.MEDIUM -> language.pick("適中", "适中")
    ReplyLengthPreference.DETAILED -> language.pick("詳細", "详细")
}
private fun tokenFieldLabel(value: TokenLimitField, language: AppLanguage) = when (value) {
    TokenLimitField.AUTO -> language.pick("自動（建議）", "自动（建议）")
    TokenLimitField.MAX_TOKENS -> "max_tokens"
    TokenLimitField.MAX_COMPLETION_TOKENS -> "max_completion_tokens"
}
