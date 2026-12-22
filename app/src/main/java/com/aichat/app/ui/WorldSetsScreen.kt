package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.Hearth
import kotlinx.coroutines.delay

/** 世界設定集：兩欄磚以條目數為主視覺，模板、匯入與新增都在底部。 */
@Composable
internal fun WorldSetsScreen(viewModel: WorldSetsViewModel, onBack: () -> Unit, language: AppLanguage) {
    val sets by viewModel.worldSets.collectAsStateWithLifecycle()
    val entryCounts by viewModel.worldEntryCounts.collectAsStateWithLifecycle()
    val countMap = remember(entryCounts) { entryCounts.associate { it.worldSetId to it.count } }
    val rows = remember(sets) { sets.chunked(2) }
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
        containerColor = Color.Transparent,
        topBar = { PageTopBar(language.pick("世界設定集", "世界设定集"), language, onBack) },
        bottomBar = {
            BottomActionBar {
                IconBlock(Icons.Default.Category, language.pick("模板", "模板"), { showTemplates = true }, size = 60.dp)
                IconBlock(Icons.Default.UploadFile, language.pick("匯入世界設定", "导入世界设定"), { launcher.launch(DOCUMENT_TYPES) }, size = 60.dp)
                PrimaryAction(language.pick("新增設定集", "新增设定集"), viewModel::newWorldSet, Modifier.weight(1f).heightIn(min = 60.dp), icon = Icons.Default.Add)
            }
        },
    ) { padding ->
        if (sets.isEmpty()) {
            EmptyState(
                language.pick("還沒有任何設定集", "还没有任何设定集"),
                language.pick("用下方按鈕手動新增、從模板快速建立，或匯入文件讓 AI 自動整理。", "用下方按钮手动新增、从模板快速建立，或导入文件让 AI 自动整理。"),
                Modifier.padding(padding),
                icon = Icons.AutoMirrored.Filled.MenuBook,
            )
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
            ) {
                itemsIndexed(rows, key = { _, row -> row.first().id }) { index, row ->
                    ChoiceRow(row.size, settle()) { column, cell ->
                        val set = row[column]
                        val count = countMap[set.id] ?: 0
                        Tile(
                            cell.heightIn(min = 150.dp), wallTone(index * 2 + column), { viewModel.editWorldSet(set) }, { pendingDelete = set },
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            HText(set.name, 20, weight = FontWeight.Black, maxLines = 3)
                            HText(language.pick("$count 條目", "$count 条目"), 26, Modifier.padding(top = 16.dp), weight = FontWeight.Black, maxLines = 1)
                        }
                    }
                }
                item(key = "hint") {
                    HText(
                        language.pick("點擊編輯，長按刪除", "点击编辑，长按删除"), 13,
                        settle().fillMaxWidth().padding(top = 2.dp), weight = FontWeight.Medium, align = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
            icon = Icons.Default.AutoAwesome,
            confirmButton = {
                PrimaryAction(
                    language.pick("開始匯入", "开始导入"),
                    {
                        viewModel.importDocument(uri, ImportTarget.WORLD_SET)
                        pendingImportUri = null
                    },
                    Modifier.fillMaxWidth(),
                )
            },
            dismissButton = { SecondaryAction(language.pick("取消", "取消"), { pendingImportUri = null }, Modifier.fillMaxWidth()) },
        ) {
            HText(
                language.pick("上傳文件後，AI 將自動拆解為世界設定條目並建立關鍵詞。", "上传文件后，AI 将自动拆解为世界设定条目并建立关键词。"),
                16, weight = FontWeight.Medium,
            )
            Tile(Modifier.fillMaxWidth(), iceTone(), shape = Hearth.BlockShape) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, null, Modifier.size(36.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        HText(pendingImportName, 17, maxLines = 2)
                        HText(language.pick("$kb KB · 預估 AI 呼叫 $calls 次", "$kb KB · 预估 AI 调用 $calls 次"), 14, weight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showTemplates) {
        val templateIcons = listOf(Icons.Default.Castle, Icons.Default.RocketLaunch, Icons.Default.LocationCity, Icons.Default.Shield)
        AppDialog(
            onDismissRequest = { showTemplates = false },
            title = language.pick("從模板建立", "从模板建立"),
            icon = Icons.Default.Category,
            dismissButton = { SecondaryAction(language.pick("取消", "取消"), { showTemplates = false }, Modifier.fillMaxWidth()) },
        ) {
            templates.chunked(2).forEachIndexed { rowIndex, row ->
                ChoiceRow(row.size) { column, cell ->
                    val template = row[column]
                    ActionTile(
                        templateIcons.getOrElse(rowIndex * 2 + column) { Icons.Default.Category }, template.name,
                        {
                            viewModel.createWorldTemplate(template)
                            showTemplates = false
                        },
                        cell,
                    )
                }
            }
        }
    }
}

/** 設定集編輯：名稱與概要一塊、掃描範圍一塊，條目是整寬磚；新增條目固定在底部。 */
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
        containerColor = Color.Transparent,
        topBar = { PageTopBar(worldSet?.name?.ifBlank { null } ?: language.pick("編輯世界設定集", "编辑世界设定集"), language, onBack) },
        bottomBar = {
            if (worldSet != null) BottomActionBar {
                PrimaryAction(
                    language.pick("新增條目", "新增条目"), { editingEntry = null; showEntryDialog = true },
                    Modifier.weight(1f).heightIn(min = 60.dp), icon = Icons.Default.Add,
                )
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
        ) {
            item {
                Tile(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DialogField(language.pick("名稱", "名称"), required = false) {
                        OutlinedTextField(
                            name,
                            { name = it },
                            Modifier.fillMaxWidth(),
                            placeholder = { HText(language.pick("設定集名稱", "设定集名称"), 15, weight = FontWeight.Normal) },
                            singleLine = true,
                            shape = appFieldShape(), colors = appFieldColors(),
                        )
                    }
                    DialogField(
                        language.pick("世界概要", "世界概要"), required = false,
                        hint = language.pick(
                            "包含：時代與科技水準、主要舞台與關鍵地點、核心衝突、主要勢力/陣營、力量/資源體系、社會規則或禁忌、角色相關重大歷史事件。",
                            "包含：时代与科技水平、主要舞台与关键地点、核心冲突、主要势力/阵营、力量/资源体系、社会规则或禁忌、角色相关重大历史事件。",
                        ),
                    ) {
                        OutlinedTextField(
                            overview,
                            { overview = it },
                            Modifier.fillMaxWidth(),
                            placeholder = { HText(language.pick("一句話概括", "一句话概括"), 15, weight = FontWeight.Normal) },
                            minLines = 3,
                            shape = appFieldShape(), colors = appFieldColors(),
                        )
                    }
                }
            }
            item {
                Tile(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HText(language.pick("掃描訊息數", "扫描消息数"), 16)
                    BigStepper(
                        depth, language,
                        onMinus = { depth = ((depth.toIntOrNull() ?: 10) - 1).coerceIn(1, 100).toString() },
                        onPlus = { depth = ((depth.toIntOrNull() ?: 10) + 1).coerceIn(1, 100).toString() },
                    )
                    HText(
                        language.pick("每次生成掃描最近 N 則訊息（1～100）", "每次生成扫描最近 N 则消息（1～100）"), 13,
                        weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item { SectionTitle(language.pick("條目", "条目"), badge = "${entries.size}") }
            if (worldSet == null) item {
                HText(language.pick("正在建立設定集...", "正在建立设定集..."), 15, Modifier.padding(horizontal = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(entries, key = { it.id }) { entry ->
                EntryTile(entry, language, { editingEntry = entry; showEntryDialog = true }, { pendingEntryDelete = entry }, settle())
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EntryTile(entry: WorldEntryEntity, language: AppLanguage, onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    val keywords = remember(entry.keywordsJson) { jsonStrings(entry.keywordsJson) }
    Tile(modifier.fillMaxWidth(), if (entry.enabled) plainTone() else mutedTone(), onClick, onLongClick, padding = PaddingValues(16.dp)) {
        HText(entry.title, 18, weight = FontWeight.Black, maxLines = 2)
        if (keywords.isNotEmpty() || entry.alwaysInclude || !entry.enabled) FlowRow(
            Modifier.padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            keywords.take(3).forEach { Tag(it, iceTone()) }
            if (entry.alwaysInclude) Tag(language.pick("每次附加", "每次附加"), butterTone())
            if (!entry.enabled) Tag(language.pick("已停用", "已停用"), inkTone())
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
        confirmButton = {
            PrimaryAction(language.pick("儲存條目", "保存条目"), { onSave(entry?.id, title, keys, content, always, enabled) }, Modifier.fillMaxWidth())
        },
        dismissButton = { SecondaryAction(language.pick("取消", "取消"), onDismiss, Modifier.fillMaxWidth()) },
    ) {
        DialogField(label = language.pick("標題", "标题"), required = true) {
            OutlinedTextField(
                title, { title = it },
                Modifier.fillMaxWidth(),
                placeholder = { HText(language.pick("例如：月蝕儀式", "例如：月蚀仪式"), 15, weight = FontWeight.Normal) },
                singleLine = true,
                shape = appFieldShape(), colors = appFieldColors(),
            )
        }
        DialogField(
            label = language.pick("關鍵詞", "关键词"),
            required = true,
            hint = language.pick("以逗號分隔：銀湖, 儀式", "以逗号分隔：银湖, 仪式"),
        ) {
            OutlinedTextField(
                keys, { keys = it },
                Modifier.fillMaxWidth(),
                placeholder = { HText(language.pick("銀湖, 儀式", "银湖, 仪式"), 15, weight = FontWeight.Normal) },
                singleLine = true,
                shape = appFieldShape(), colors = appFieldColors(),
            )
        }
        DialogField(label = language.pick("內容", "内容"), required = true) {
            OutlinedTextField(
                content, { content = it },
                Modifier.fillMaxWidth(),
                placeholder = { HText(language.pick("命中關鍵詞時附加給 AI 的世界知識……", "命中关键词时附加给 AI 的世界知识……"), 15, weight = FontWeight.Normal) },
                minLines = 4,
                shape = appFieldShape(), colors = appFieldColors(),
            )
        }
        ToggleLine(language.pick("每次送出時附加", "每次送出时附加"), language.pick("不掃描關鍵詞，永遠注入", "不扫描关键词，永远注入"), always) { always = it }
        ToggleLine(language.pick("啟用", "启用"), language.pick("關閉後此條目不會被觸發", "关闭后此条目不会被触发"), enabled) { enabled = it }
    }
}

@Composable
private fun DialogField(
    label: String,
    required: Boolean,
    hint: String? = null,
    content: @Composable () -> Unit,
) {
    Column {
        FieldLabel(label, required)
        content()
        hint?.let { HText(it, 13, Modifier.padding(top = 6.dp), weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
