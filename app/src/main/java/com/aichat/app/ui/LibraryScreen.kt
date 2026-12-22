package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.Hearth

/** 資料庫：世界設定集佔大磚，新增與匯入疊在旁邊，Persona 以左右交錯的不等寬磚排列。 */
@Composable
internal fun LibraryScreen(onOpenWorldSets: () -> Unit, profilesViewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, language: AppLanguage, showBottomBar: Boolean = true) {
    val personas by profilesViewModel.personas.collectAsStateWithLifecycle()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { profilesViewModel.importDocument(it, ImportTarget.PERSONA) } }
    val rows = remember(personas) { personas.chunked(2) }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { LargeTitleHeader(language.pick("資料庫", "资料库")) },
        bottomBar = { if (showBottomBar) RootBottomBar(Screen.LIBRARY, language, onRootSelected) },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
        ) {
            item {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                    Tile(
                        Modifier.weight(1.45f).fillMaxHeight().heightIn(min = 226.dp), pineTone(), onOpenWorldSets,
                        padding = PaddingValues(20.dp), verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(48.dp))
                        Column(Modifier.padding(top = 20.dp)) {
                            HText(language.pick("世界設定集", "世界设定集"), 26, weight = FontWeight.Black)
                            HText(language.pick("地點、人物關係與規則", "地点、人物关系与规则"), 14, Modifier.padding(top = 4.dp), weight = FontWeight.Medium)
                        }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                        ActionTile(
                            Icons.Default.PersonAdd, language.pick("新增 Persona", "新增 Persona"),
                            { profilesViewModel.newProfile(ProfileType.PERSONA) },
                            Modifier.fillMaxWidth().weight(1f), butterTone(),
                        )
                        ActionTile(
                            Icons.Default.UploadFile, language.pick("匯入 Persona", "导入 Persona"),
                            { launcher.launch(DOCUMENT_TYPES) },
                            Modifier.fillMaxWidth().weight(1f), iceTone(),
                        )
                    }
                }
            }
            item { SectionTitle("Persona", badge = if (personas.isEmpty()) null else "${personas.size}") }
            if (personas.isEmpty()) {
                item {
                    Tile(Modifier.appearLate().fillMaxWidth()) {
                        HText(language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"), 16, weight = FontWeight.Medium)
                    }
                }
            }
            itemsIndexed(rows, key = { _, row -> row.first().id }) { index, row ->
                Row(settle().fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                    row.forEachIndexed { column, profile ->
                        val wide = (index + column) % 2 == 0
                        ProfileRow(profile, false, profilesViewModel, language, Modifier.weight(if (wide) 1.45f else 1f).fillMaxHeight(),
                            if (wide) plainTone() else mutedTone())
                    }
                }
            }
            item(key = "hint") {
                HText(
                    language.pick("Persona 可以不存在，不影響一般聊天。", "Persona 可以不存在，不影响一般聊天。"), 13,
                    settle().padding(horizontal = 4.dp), weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
