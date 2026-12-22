package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.*

/** 資料庫＝資料槽：世界設定集是一格大槽，Persona 是一排插在下面的薄卡。 */
@Composable
internal fun LibraryScreen(onOpenWorldSets: () -> Unit, profilesViewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, language: AppLanguage, showBottomBar: Boolean = true) =
    WithDeck(showBottomBar, Screen.LIBRARY, language, onRootSelected) {
        val personas by profilesViewModel.personas.collectAsStateWithLifecycle()
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { profilesViewModel.importDocument(it, ImportTarget.PERSONA) } }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { LargeTitleHeader(language.pick("資料庫", "资料库")) },
            bottomBar = {
                BottomActionBar {
                    SecondaryAction(language.pick("匯入 Persona", "导入 Persona"), { launcher.launch(DOCUMENT_TYPES) }, Modifier.weight(1f))
                    PrimaryAction(language.pick("新增 Persona", "新增 Persona"), { profilesViewModel.newProfile(ProfileType.PERSONA) }, Modifier.weight(1f))
                }
            },
        ) { padding ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 24.dp),
            ) {
                item {
                    CutPanel(onClick = onOpenWorldSets, cut = 24.dp, line = MaterialTheme.colorScheme.outline, padding = PaddingValues(0.dp)) {
                        Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                            Port(Modifier.fillMaxHeight(), width = 46.dp)
                            Column(Modifier.weight(1f).padding(start = 18.dp, top = 28.dp, bottom = 28.dp)) {
                                Block(language.pick("世界設定集", "世界设定集"), 26)
                                Spacer(Modifier.height(6.dp))
                                Note(language.pick("地點、人物關係與規則", "地点、人物关系与规则"))
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward, null,
                                Modifier.padding(horizontal = 18.dp).size(26.dp), tint = MaterialTheme.colorScheme.mark,
                            )
                        }
                    }
                }
                item { SectionTitle("Persona", badge = if (personas.isEmpty()) null else "${personas.size}") }
                if (personas.isEmpty()) {
                    item {
                        Note(
                            language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"),
                            Modifier.appearLate().fillMaxWidth().cornerMarks(MaterialTheme.colorScheme.outline).padding(18.dp),
                        )
                    }
                }
                itemsIndexed(personas, key = { _, it -> it.id }) { index, persona -> ProfileRow(persona, false, profilesViewModel, language, index, settle()) }
                item(key = "hint") {
                    Note(
                        language.pick("Persona 可以不存在，不影響一般聊天。", "Persona 可以不存在，不影响一般聊天。"),
                        settle().padding(vertical = 16.dp),
                    )
                }
            }
        }
    }

/** 插槽的端子：黑底上幾道橫條。 */
@Composable
internal fun Port(modifier: Modifier = Modifier, width: Dp = 26.dp) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier.width(width).drawBehind {
            drawRect(scheme.surfaceVariant)
            val bar = 3.dp.toPx()
            val gap = 5.dp.toPx()
            val pad = size.width * 0.26f
            var y = gap * 2
            while (y + bar < size.height - gap * 1.5f) {
                drawRect(scheme.outline, Offset(pad, y), Size(size.width - pad * 2, bar))
                y += bar + gap
            }
        },
    )
}
