package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*

@Composable
internal fun LibraryScreen(onOpenWorldSets: () -> Unit, profilesViewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, language: AppLanguage, showBottomBar: Boolean = true) {
    val personas by profilesViewModel.personas.collectAsStateWithLifecycle()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { profilesViewModel.importDocument(it, ImportTarget.PERSONA) } }
    val inset = LocalFloatingBarInset.current
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = { LargeTitleHeader(language.pick("資料庫", "资料库")) },
        bottomBar = { if (showBottomBar) RootBottomBar(Screen.LIBRARY, language, onSelect = onRootSelected) },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = inset + 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "worlds") { WorldSetsBanner(language, onOpenWorldSets) }
            item(key = "persona-title") {
                Row(Modifier.padding(start = 4.dp, top = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Persona", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                        Text(
                            language.pick("Persona 可以不存在，不影響一般聊天。", "Persona 可以不存在，不影响一般聊天。"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    BarAction(Icons.Default.UploadFile, language.pick("匯入 Persona", "导入 Persona")) { launcher.launch(DOCUMENT_TYPES) }
                    BarAction(Icons.Default.Add, language.pick("新增 Persona", "新增 Persona")) { profilesViewModel.newProfile(ProfileType.PERSONA) }
                }
            }
            if (personas.isEmpty()) {
                item(key = "persona-empty") {
                    ItemCard(Modifier.appearLate()) {
                        Text(
                            language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"),
                            Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            items(personas, key = { it.id }) { ProfileRow(it, false, profilesViewModel, language, settle()) }
        }
    }
}

/** 世界設定集入口：一整面冰壁，放在最上方。 */
@Composable
private fun WorldSetsBanner(language: AppLanguage, onClick: () -> Unit) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 188.dp)
            .clippedClickable(shape, onClick)
            .iceSurface("world-sets", 200f)
            .border(1.dp, Color.White.copy(alpha = 0.32f), shape)
            .padding(24.dp),
    ) {
        Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.align(Alignment.TopStart).size(38.dp), tint = Color.White)
        Row(Modifier.align(Alignment.BottomStart).padding(top = 62.dp), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text(language.pick("世界設定集", "世界设定集"), style = MaterialTheme.typography.headlineMedium, color = Color.White)
                Text(language.pick("地點、人物關係與規則", "地点、人物关系与规则"), style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.88f))
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(26.dp), tint = Color.White)
        }
    }
}
