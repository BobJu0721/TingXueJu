package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.*

/** 資料庫＝藏經櫃：世界設定集是一座對開的經櫃，Persona 是攤在下面的一冊竹簡。 */
@Composable
internal fun LibraryScreen(onOpenWorldSets: () -> Unit, profilesViewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, language: AppLanguage, showBottomBar: Boolean = true) =
    WithSword(showBottomBar, Screen.LIBRARY, language, onRootSelected) {
        val personas by profilesViewModel.personas.collectAsStateWithLifecycle()
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { profilesViewModel.importDocument(it, ImportTarget.PERSONA) } }
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { LargeTitleHeader(language.pick("資料庫", "资料库")) },
            bottomBar = {
                BottomActionBar(rod = false) {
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
                    SutraCabinet(
                        language.pick("世界設定集", "世界设定集"),
                        language.pick("地點、人物關係與規則", "地点、人物关系与规则"),
                        onOpenWorldSets,
                    )
                }
                item { SectionTitle("Persona", badge = if (personas.isEmpty()) null else "${personas.size}") }
                if (personas.isEmpty()) {
                    item {
                        Note(
                            language.pick("尚未建立 Persona。你仍然可以不指定身份直接聊天。", "尚未建立 Persona。你仍然可以不指定身份直接聊天。"),
                            Modifier.appearLate().fillMaxWidth().cornerFrets(MaterialTheme.colorScheme.outline).padding(18.dp),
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

/** 對開經櫃：上方懸匾寫名稱，兩扇櫃門各有櫺格，中間一枚銅鎖。 */
@Composable
private fun SutraCabinet(title: String, detail: String, onOpen: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val eave = 10.dp.toPx()
                val foot = 9.dp.toPx()
                val side = 8.dp.toPx()
                val post = 7.dp.toPx()
                val body = Size(size.width - side * 2, size.height - eave - foot)
                drawRect(scheme.wood, Offset(side, eave), body)
                // 櫃簷與櫃腳。
                drawRect(scheme.woodShade, Offset.Zero, Size(size.width, eave))
                drawRect(Brass, Offset(0f, eave - 2.dp.toPx()), Size(size.width, 2.dp.toPx()))
                listOf(side, size.width - side - post * 3).forEach { drawRect(scheme.woodShade, Offset(it, size.height - foot), Size(post * 3, foot)) }
                // 兩扇門的邊框與櫺格。
                val doorTop = eave + DoorTop.toPx()
                val doorHeight = size.height - foot - doorTop - post
                val mid = size.width / 2
                listOf(side + post to mid - 2.dp.toPx(), mid + 2.dp.toPx() to size.width - side - post).forEach { (from, to) ->
                    drawRect(scheme.woodShade, Offset(from, doorTop), Size(to - from, doorHeight))
                    val bar = 2.dp.toPx()
                    val cols = 5
                    for (i in 0..cols) drawRect(scheme.wood, Offset(from + (to - from - bar) * i / cols, doorTop), Size(bar, doorHeight))
                    for (i in 0..2) drawRect(scheme.wood, Offset(from, doorTop + (doorHeight - bar) * i / 2), Size(to - from, bar))
                }
                val lock = Offset(mid, doorTop + doorHeight / 2)
                drawCircle(Brass, 15.dp.toPx(), lock)
                drawCircle(scheme.woodShade, 11.dp.toPx(), lock, style = Stroke(1.5.dp.toPx()))
                drawRect(scheme.woodShade, Offset(mid - 1.5.dp.toPx(), lock.y - 5.dp.toPx()), Size(3.dp.toPx(), 10.dp.toPx()))
            }
            .clickable(onClick = onOpen)
            .padding(top = 22.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            Modifier.padding(horizontal = 26.dp).fillMaxWidth().heightIn(min = 88.dp).plaque(Color(0xFF1D1512), Brass, corner = 9.dp, width = 2.dp, inner = true).padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Block(title, 26, color = Color(0xFFE6BE72), align = TextAlign.Center)
            Note(detail, color = OnCloth)
        }
        Spacer(Modifier.height(86.dp))
    }
}

private val DoorTop = 112.dp
