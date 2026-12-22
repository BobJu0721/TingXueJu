package com.aichat.app.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.delay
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.*

/** 世界設定集＝兩欄資料槽：每格下緣是真實的條目數。 */
@Composable
internal fun WorldSetsScreen(viewModel: WorldSetsViewModel, onBack: () -> Unit, language: AppLanguage) {
    val sets by viewModel.worldSets.collectAsStateWithLifecycle()
    val entryCounts by viewModel.worldEntryCounts.collectAsStateWithLifecycle()
    val countMap = remember(entryCounts) { entryCounts.associate { it.worldSetId to it.count } }
    val templates = viewModel.worldTemplates
    var showTemplates by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<WorldSetEntity?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    var pendingImportUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var pendingImportName by remember { mutableStateOf("") }
    var pendingImportSize by remember { mutableStateOf(0L) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            var n = "document"
            var s = 0L
            context.contentResolver.query(it, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME, android.provider.OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    n = c.getString(0) ?: n
                    s = if (c.isNull(1)) 0L else c.getLong(1)
                }
            }
            pendingImportName = n
            pendingImportSize = s
            pendingImportUri = it
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(language.pick("世界設定集", "世界设定集"), language, onBack) },
        bottomBar = {
            BottomActionBar {
                SecondaryAction(language.pick("模板", "模板"), { showTemplates = true }, Modifier.weight(0.8f))
                SecondaryAction(language.pick("匯入", "导入"), { launcher.launch(DOCUMENT_TYPES) }, Modifier.weight(0.8f))
                PrimaryAction(language.pick("新增設定集", "新增设定集"), viewModel::newWorldSet, Modifier.weight(1.4f))
            }
        },
    ) { padding ->
        if (sets.isEmpty()) {
            EmptyState(
                language.pick("還沒有任何設定集", "还没有任何设定集"),
                language.pick("可以手動新增、從模板快速建立，\n或匯入文件讓 AI 自動整理。", "可以手动新增、从模板快速建立，\n或导入文件让 AI 自动整理。"),
                Modifier.padding(padding),
            )
        } else {
            LazyVerticalGrid(
                GridCells.Fixed(2),
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(sets, key = { it.id }) { set ->
                    val count = countMap[set.id] ?: 0
                    BookCase(settle(), set.name, language.pick("$count 條目", "$count 条目"), set.id, { viewModel.editWorldSet(set) }, { pendingDelete = set })
                }
                item(key = "hint", span = { GridItemSpan(maxLineSpan) }) {
                    Note(language.pick("點擊編輯，長按刪除", "点击编辑，长按删除"), settle().padding(vertical = 8.dp))
                }
            }
        }
    }

    pendingDelete?.let { set ->
        DeleteConfirmDialog(
            title = language.pick("刪除世界設定集", "删除世界设定集"),
            message = set.name,
            language = language,
            onConfirm = {
                viewModel.deleteWorldSet(set)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }

    pendingImportUri?.let { uri ->
        val kb = (pendingImportSize / 1024L).coerceAtLeast(1L)
        val calls = (pendingImportSize / 2048L).coerceAtLeast(1L)
        AppDialog(
            onDismissRequest = { pendingImportUri = null },
            title = language.pick("由 AI 整理匯入", "由 AI 整理导入"),
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Note(language.pick("上傳文件後，AI 將自動拆解為世界設定條目並建立關鍵詞。", "上传文件后，AI 将自动拆解为世界设定条目并建立关键词。"))
                    Hairline()
                    Column {
                        Block(pendingImportName, 17, maxLines = 2)
                        Annot(language.pick("$kb KB · 預估 AI 呼叫 $calls 次", "$kb KB · 预估 AI 调用 $calls 次"), maxLines = 2)
                    }
                }
            },
            confirmButton = {
                PrimaryAction(language.pick("開始匯入", "开始导入"), {
                    viewModel.importDocument(uri, ImportTarget.WORLD_SET)
                    pendingImportUri = null
                })
            },
            dismissButton = { QuietAction(language.pick("取消", "取消"), { pendingImportUri = null }) },
        )
    }

    if (showTemplates) {
        AppDialog(
            onDismissRequest = { showTemplates = false },
            title = language.pick("從模板建立", "从模板建立"),
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    templates.forEachIndexed { index, template ->
                        Column(
                            Modifier.fillMaxWidth().clickable {
                                viewModel.createWorldTemplate(template)
                                showTemplates = false
                            },
                        ) {
                            Row(Modifier.padding(vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                                IndexBlock(indexLabel(index))
                                Spacer(Modifier.width(12.dp))
                                Block(template.name, 17)
                            }
                            Hairline()
                        }
                    }
                }
            },
            dismissButton = { QuietAction(language.pick("取消", "取消"), { showTemplates = false }) },
        )
    }
}

/** 設定集內頁：上半是編號表單，下半是條目槽。 */
@Composable
internal fun WorldSetEditScreen(viewModel: WorldSetsViewModel, language: AppLanguage, onBack: () -> Unit) {
    val worldSet by viewModel.editingWorldSet.collectAsStateWithLifecycle()
    val entries by viewModel.editingWorldEntries.collectAsStateWithLifecycle()
    var name by remember(worldSet?.id) { mutableStateOf(worldSet?.name.orEmpty()) }
    var overview by remember(worldSet?.id) { mutableStateOf(worldSet?.overview.orEmpty()) }
    var depth by remember(worldSet?.id) { mutableStateOf((worldSet?.scanDepth ?: 10).toString()) }
    var editingEntry by remember { mutableStateOf<WorldEntryEntity?>(null) }
    var pendingEntryDelete by remember { mutableStateOf<WorldEntryEntity?>(null) }
    var showEntryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(worldSet?.id, name, overview, depth) {
        val current = worldSet ?: return@LaunchedEffect
        val scanDepth = depth.toIntOrNull() ?: current.scanDepth
        if (name.trim() == current.name && overview.trim() == current.overview && scanDepth.coerceIn(1, 100) == current.scanDepth) return@LaunchedEffect
        delay(600)
        viewModel.updateWorldSetMetadata(name, overview, scanDepth)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(worldSet?.name?.ifBlank { null } ?: language.pick("編輯世界設定集", "编辑世界设定集"), language, onBack) },
        bottomBar = {
            if (worldSet != null) BottomActionBar {
                PrimaryAction(language.pick("新增條目", "新增条目"), { editingEntry = null; showEntryDialog = true }, Modifier.fillMaxWidth())
            }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(start = PageMargin, end = PageMargin, bottom = 28.dp)) {
            item {
                FormSection(0, language.pick("設定集資料", "设定集资料")) {
                    LabeledField(language.pick("名稱", "名称")) {
                        InkField(name, { name = it }, Modifier.fillMaxWidth(), placeholder = language.pick("設定集名稱", "设定集名称"), singleLine = true)
                    }
                    LabeledField(
                        language.pick("世界概要", "世界概要"),
                        hint = language.pick(
                            "包含：時代與科技水準、主要舞台與關鍵地點、核心衝突、主要勢力/陣營、力量/資源體系、社會規則或禁忌、角色相關重大歷史事件。",
                            "包含：时代与科技水平、主要舞台与关键地点、核心冲突、主要势力/阵营、力量/资源体系、社会规则或禁忌、角色相关重大历史事件。",
                        ),
                    ) {
                        InkField(overview, { overview = it }, Modifier.fillMaxWidth(), placeholder = language.pick("一句話概括", "一句话概括"), minLines = 3)
                    }
                    LabeledField(
                        language.pick("掃描訊息數", "扫描消息数"),
                        hint = language.pick("每次生成掃描最近 N 則訊息（1～100）", "每次生成扫描最近 N 则消息（1～100）"),
                    ) {
                        Stepper(
                            depth, language,
                            onMinus = { depth = ((depth.toIntOrNull() ?: 10) - 1).coerceIn(1, 100).toString() },
                            onPlus = { depth = ((depth.toIntOrNull() ?: 10) + 1).coerceIn(1, 100).toString() },
                        )
                    }
                }
            }
            item { SectionTitle(language.pick("條目", "条目"), badge = "${entries.size}", index = 1) }
            if (worldSet == null) item { Note(language.pick("正在建立設定集...", "正在建立设定集..."), Modifier.padding(vertical = 12.dp)) }
            itemsIndexed(entries, key = { _, it -> it.id }) { index, entry ->
                val scheme = MaterialTheme.colorScheme
                Plaque(
                    settle().padding(bottom = 6.dp),
                    onClick = { editingEntry = entry; showEntryDialog = true }, onLongClick = { pendingEntryDelete = entry },
                    strip = if (entry.enabled) scheme.primary else scheme.outlineVariant, corner = 12.dp,
                    padding = PaddingValues(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Annot(indexLabel(index), size = 14)
                        Spacer(Modifier.width(12.dp))
                        Block(entry.title, 17, Modifier.weight(1f), maxLines = 2, color = if (entry.enabled) scheme.onBackground else scheme.onSurfaceVariant)
                        Spacer(Modifier.width(10.dp))
                        Tag(
                            if (entry.enabled) language.pick("啟用", "启用") else language.pick("已關閉", "已关闭"),
                            tone = if (entry.enabled) scheme.primary else scheme.onSurfaceVariant,
                        )
                    }
                    val always = if (entry.alwaysInclude) listOf(language.pick("每次附加", "每次附加")) else emptyList()
                    val line = (always + jsonStrings(entry.keywordsJson).take(3)).joinToString("、")
                    if (line.isNotBlank()) Text(
                        line, Modifier.padding(top = 4.dp), fontSize = 14.sp, lineHeight = 21.sp, color = scheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

    pendingEntryDelete?.let { entry ->
        DeleteConfirmDialog(
            title = language.pick("刪除條目", "删除条目"),
            message = entry.title,
            language = language,
            onConfirm = {
                viewModel.deleteWorldEntry(entry)
                pendingEntryDelete = null
            },
            onDismiss = { pendingEntryDelete = null },
        )
    }

    if (showEntryDialog) {
        WorldEntryDialog(editingEntry, language, { showEntryDialog = false }) { id, title, keys, content, always, enabled ->
            viewModel.saveWorldEntry(id, title, keys, content, always, enabled)
            showEntryDialog = false
        }
    }
}

@Composable
private fun WorldEntryDialog(
    entry: WorldEntryEntity?,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, String, Boolean, Boolean) -> Unit,
) {
    var title by remember(entry?.id) { mutableStateOf(entry?.title.orEmpty()) }
    var keys by remember(entry?.id) { mutableStateOf(entry?.let { jsonStrings(it.keywordsJson).joinToString(", ") }.orEmpty()) }
    var content by remember(entry?.id) { mutableStateOf(entry?.content.orEmpty()) }
    var always by remember(entry?.id) { mutableStateOf(entry?.alwaysInclude ?: false) }
    var enabled by remember(entry?.id) { mutableStateOf(entry?.enabled ?: true) }

    AppDialog(
        onDismissRequest = onDismiss,
        title = if (entry == null) language.pick("新增條目", "新增条目") else language.pick("編輯條目", "编辑条目"),
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                LabeledField(language.pick("標題", "标题"), required = true) {
                    InkField(title, { title = it }, Modifier.fillMaxWidth(), placeholder = language.pick("例如：月蝕儀式", "例如：月蚀仪式"), singleLine = true)
                }
                LabeledField(language.pick("關鍵詞", "关键词"), required = true, hint = language.pick("以逗號分隔：銀湖, 儀式", "以逗号分隔：银湖, 仪式")) {
                    InkField(keys, { keys = it }, Modifier.fillMaxWidth(), placeholder = language.pick("銀湖, 儀式", "银湖, 仪式"), singleLine = true)
                }
                LabeledField(language.pick("內容", "内容"), required = true) {
                    InkField(content, { content = it }, Modifier.fillMaxWidth(),
                        placeholder = language.pick("命中關鍵詞時附加給 AI 的世界知識……", "命中关键词时附加给 AI 的世界知识……"), minLines = 4)
                }
                Column {
                    ToggleLine(language.pick("每次送出時附加", "每次送出时附加"), language.pick("不掃描關鍵詞，永遠注入", "不扫描关键词，永远注入"), always) { always = it }
                    ToggleLine(language.pick("啟用", "启用"), language.pick("關閉後此條目不會被觸發", "关闭后此条目不会被触发"), enabled) { enabled = it }
                }
            }
        },
        confirmButton = { PrimaryAction(language.pick("儲存條目", "保存条目"), { onSave(entry?.id, title, keys, content, always, enabled) }) },
        dismissButton = { QuietAction(language.pick("取消", "取消"), onDismiss) },
    )
}

/** 函套：布面書匣，左緣兩枚骨籤扣住，題簽直書。 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun BookCase(modifier: Modifier, name: String, count: String, seed: String, onOpen: () -> Unit, onDelete: () -> Unit) {
    val cloth = clothColor(seed)
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .sink(source, 0.025f)
            .drawBehind {
                drawRect(cloth)
                drawRect(Color.Black.copy(alpha = 0.18f), size = Size(26.dp.toPx(), size.height))
                drawRect(OnCloth.copy(alpha = 0.28f), style = Stroke(1.dp.toPx()))
                listOf(0.24f, 0.70f).forEach { at ->
                    val y = size.height * at
                    drawRect(OnCloth.copy(alpha = 0.4f), Offset(8.dp.toPx(), y - 1.dp.toPx()), Size(30.dp.toPx(), 5.dp.toPx()))
                    drawRect(Color(0xFFEADFC4), Offset(20.dp.toPx(), y - 7.dp.toPx()), Size(6.dp.toPx(), 17.dp.toPx()))
                }
            }
            .combinedClickable(source, LocalIndication.current, onClick = onOpen, onLongClick = onDelete)
            .heightIn(min = 186.dp)
            .height(IntrinsicSize.Min)
            .padding(start = 44.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Annot(count, Modifier.weight(1f).align(Alignment.Bottom).padding(end = 6.dp), size = 14, color = OnCloth, weight = FontWeight.Bold, maxLines = 2)
        BookTitleSlip(name, 18, 6, 2)
    }
}
