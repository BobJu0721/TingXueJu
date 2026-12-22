package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.ChatViewModel
import com.aichat.app.pick
import com.aichat.app.data.AppLanguage
import kotlin.math.roundToInt

@Composable
internal fun ChatAppearanceScreen(vm: ChatViewModel, language: AppLanguage, onBack: () -> Unit) {
    val selectedId by vm.selectedConversationId.collectAsStateWithLifecycle()
    val id = rememberSaveable { selectedId.orEmpty() }
    val conversations by vm.conversations.collectAsStateWithLifecycle()
    val updating by vm.isSavingAppearance.collectAsStateWithLifecycle()
    val conversation = conversations.firstOrNull { it.id == id && id == selectedId }
    var transparency by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf(false) }
    val savedOpacity by rememberUpdatedState(conversation?.messageBubbleOpacity ?: 1f)
    LaunchedEffect(conversation?.messageBubbleOpacity) {
        if (!dragging && !pending) transparency = 1f - (conversation?.messageBubbleOpacity ?: 1f).coerceIn(0.35f, 1f)
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.setConversationBackground(uri, id)
    }
    ChatSettingsPage(language.pick("外觀設定", "外观设置"), language, onBack) {
        SettingNote(language.pick("變更會自動儲存。", "更改会自动保存。"))
        if (conversation == null) Text(language.pick("這段對話已不存在或已切換，請返回。", "这段对话已不存在或已切换，请返回。"))
        else {
            // 先看到效果再調整：上方是縮小的聊天場景，拖曳滑桿時面板即時變化。
            val shape = RoundedCornerShape(32.dp)
            var sceneSize by remember { mutableStateOf(IntSize.Zero) }
            Box(Modifier.fillMaxWidth().height(230.dp).clip(shape).border(1.dp, icePanelBorder(), shape).onSizeChanged { sceneSize = it }) {
                IceBackdrop(conversation.id)
                if (sceneSize != IntSize.Zero) ChatBackground(conversation.backgroundImagePath, isDarkIce(), sceneSize.width, sceneSize.height)
                Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.SpaceEvenly) {
                    Text(
                        language.pick("訊息泡泡", "消息气泡"),
                        Modifier.fillMaxWidth(0.86f).icePanel(RoundedCornerShape(22.dp), messagePanelColor(1f - transparency)).padding(18.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        language.pick("你的訊息", "你的消息"),
                        Modifier.align(Alignment.End).fillMaxWidth(0.55f).icePanel(RoundedCornerShape(22.dp), userPanelColor(1f - transparency)).padding(horizontal = 18.dp, vertical = 14.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (updating) CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            IceGroup(language.pick("泡泡・背景透明度", "泡泡・背景透明度")) {
                Text("${(transparency * 100).roundToInt()}%", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Slider(transparency, { dragging = true; transparency = it }, valueRange = 0f..0.65f,
                    onValueChangeFinished = {
                        pending = true
                        vm.updateMessageBubbleOpacity(1f - transparency, id) { persisted ->
                            transparency = 1f - (persisted ?: savedOpacity)
                            pending = false
                        }
                        dragging = false
                    }, enabled = !pending)
                SettingNote(language.pick("越高越透明，最低仍保留可讀性。", "越高越透明，最低仍保留可读性。"))
            }
            IceGroup(language.pick("背景圖", "背景图")) {
                Button({ launcher.launch(arrayOf("image/*")) }, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = !updating, shape = appButtonShape()) {
                    Icon(Icons.Default.Image, null)
                    Spacer(Modifier.width(10.dp))
                    Text(language.pick("上傳圖片", "上传图片"))
                }
                if (conversation.backgroundImagePath.isNotBlank()) OutlinedButton({ vm.clearConversationBackground(id) },
                    Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled = !updating, shape = appButtonShape()) {
                    Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(10.dp))
                    Text(language.pick("移除背景", "移除背景"), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
