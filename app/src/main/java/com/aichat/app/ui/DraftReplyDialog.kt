package com.aichat.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aichat.app.DraftReplyState
import com.aichat.app.data.AppLanguage
import com.aichat.app.pick
import com.aichat.app.ui.theme.Hearth

@Composable
internal fun DraftReplyDialog(
    state: DraftReplyState,
    language: AppLanguage,
    onInstruction: (String) -> Unit,
    onGenerate: () -> Unit,
    onStop: () -> Unit,
    onDismiss: () -> Unit,
    onAccept: (Boolean) -> Unit,
    onDismissReplacement: () -> Unit,
) {
    BottomPanel(onDismiss) {
        PanelTitle(language.pick("幫我擬回覆", "帮我拟回复"))
        Spacer(Modifier.height(14.dp))
        Column(
            Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
        ) {
            if (state.existingInput.isNotEmpty()) DraftBlock(
                language.pick("目前的輸入草稿（作為參考）", "当前输入草稿（作为参考）"), state.existingInput, iceTone(), 100.dp,
            )
            OutlinedTextField(
                value = state.instruction,
                onValueChange = onInstruction,
                enabled = !state.generating,
                label = { Text(language.pick("這次想表達的意思（選填）", "这次想表达的意思（选填）")) },
                modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4,
                shape = appFieldShape(), colors = appFieldColors(),
            )
            if (state.generating) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(Modifier.size(26.dp), strokeWidth = 4.dp)
                    HText(language.pick("正在擬回覆…", "正在拟回复…"), 16)
                }
            }
            if (state.content.isNotBlank()) DraftBlock(language.pick("草稿預覽", "草稿预览"), state.content, butterTone(), 220.dp)
            if (state.incomplete) HText(language.pick("尚未完成", "尚未完成"), 14, color = MaterialTheme.colorScheme.onSurfaceVariant)
            state.error?.let { HText(it, 15, color = MaterialTheme.colorScheme.error) }
        }
        Spacer(Modifier.height(16.dp))
        // 按鈕固定在面板底部；還沒有草稿時主動作是「產生」，有草稿後換成「填入」。
        val hasDraft = state.content.isNotBlank()
        val generateLabel = if (state.generating) language.pick("停止", "停止")
            else if (!hasDraft) language.pick("產生草稿", "产生草稿")
            else language.pick("再擬一版", "再拟一版")
        val generate = if (state.generating) onStop else onGenerate
        val acceptEnabled = !state.generating && hasDraft && state.error == null
        Column(verticalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
            if (hasDraft && !state.generating) PrimaryAction(language.pick("填入輸入框", "填入输入框"), { onAccept(false) }, Modifier.fillMaxWidth(), enabled = acceptEnabled)
            else PrimaryAction(generateLabel, generate, Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                SecondaryAction(language.pick("取消", "取消"), onDismiss, Modifier.weight(1f))
                if (hasDraft && !state.generating) SecondaryAction(generateLabel, generate, Modifier.weight(1f))
                else SecondaryAction(language.pick("填入輸入框", "填入输入框"), { onAccept(false) }, Modifier.weight(1f), enabled = acceptEnabled)
            }
        }
    }
    state.replacementInput?.let { previous ->
        AppDialog(
            onDismissRequest = onDismissReplacement,
            title = language.pick("取代輸入草稿？", "替换输入草稿？"),
            confirmButton = { PrimaryAction(language.pick("取代", "替换"), { onAccept(true) }, Modifier.fillMaxWidth()) },
            dismissButton = { SecondaryAction(language.pick("保留原稿", "保留原稿"), onDismissReplacement, Modifier.fillMaxWidth()) },
        ) {
            HText(language.pick("原本的輸入內容將被代擬草稿取代。", "原本的输入内容将被代拟草稿替换。"), 16, weight = FontWeight.Medium)
            Tile(Modifier.fillMaxWidth(), mutedTone(), shape = Hearth.BlockShape, padding = PaddingValues(14.dp)) {
                HText(previous, 15, Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState()), weight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun DraftBlock(label: String, text: String, tone: Tone, maxHeight: Dp) {
    Tile(Modifier.fillMaxWidth(), tone, shape = Hearth.BlockShape, padding = PaddingValues(14.dp)) {
        HText(label, 14, weight = FontWeight.Black)
        Spacer(Modifier.height(6.dp))
        SelectionContainer {
            HText(text, 16, Modifier.fillMaxWidth().heightIn(max = maxHeight).verticalScroll(rememberScrollState()), weight = FontWeight.Medium)
        }
    }
}
