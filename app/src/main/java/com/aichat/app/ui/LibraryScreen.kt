package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.BookSerif

/** 資料庫＝條列清單：世界設定集一行，其下是 Persona 名單。 */
@Composable
internal fun LibraryScreen(onOpenWorldSets: () -> Unit, profilesViewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, language: AppLanguage, showBottomBar: Boolean = true) =
    WithSpine(showBottomBar, Screen.LIBRARY, language, onRootSelected) {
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
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
                item {
                    Entry(onClick = onOpenWorldSets, verticalPadding = 24, line = false) {
                        Text(
                            language.pick("世界設定集", "世界设定集"),
                            fontFamily = BookSerif, fontSize = 24.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(Modifier.height(4.dp))
                        Note(language.pick("地點、人物關係與規則", "地点、人物关系与规则"))
                    }
                }
                item { SectionTitle("Persona", modifier = Modifier.padding(horizontal = PageMargin)) }
                if (personas.isEmpty()) {
                    item {
                        Note(
                            language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"),
                            Modifier.appearLate().padding(horizontal = PageMargin, vertical = 12.dp),
                        )
                    }
                }
                items(personas, key = { it.id }) { ProfileRow(it, false, profilesViewModel, language, settle()) }
                item(key = "hint") {
                    Note(
                        language.pick("Persona 可以不存在，不影響一般聊天。", "Persona 可以不存在，不影响一般聊天。"),
                        settle().padding(horizontal = PageMargin, vertical = 16.dp),
                    )
                }
            }
        }
    }
