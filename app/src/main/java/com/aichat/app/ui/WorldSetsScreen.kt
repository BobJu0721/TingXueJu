package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.AppLanguage
import com.aichat.app.data.WorldEntryEntity
import com.aichat.app.data.WorldSetEntity
import kotlinx.coroutines.delay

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
        containerColor = Color.Transparent,
        topBar = { PageTopBar(language.pick("世界設定集", "世界设定集"), language, onBack, actions = {
            BarAction(Icons.Default.AutoAwesome, language.pick("模板", "模板")) { showTemplates = true }
            BarAction(Icons.Default.UploadFile, language.pick("匯入世界設定", "导入世界设定")) { launcher.launch(DOCUMENT_TYPES) }
        }) },
        floatingActionButton = {
            FloatingAdd(language.pick("新增設定集", "新增设定集"), onClick = viewModel::newWorldSet)
        },
    ) { padding ->
        if (sets.isEmpty()) {
            EmptyState(
                language.pick("還沒有任何設定集", "还没有任何设定集"),
                language.pick("右下「＋」手動新增，\n右上角星芒可從模板快速建立，\n或匯入讓 AI 從文件自動整理。", "右下「＋」手动新增，\n右上角星芒可从模板快速建立，\n或汇入让 AI 从文件自动整理。"),
                Modifier.padding(padding),
                icon = Icons.AutoMirrored.Filled.MenuBook,
            )
        } else {
            // 兩欄冰磚：設定集不多但各自成冊，用書架的方式排開。
            LazyVerticalGrid(
                GridCells.Adaptive(150.dp),
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(sets, key = { it.id }) { set ->
                    val count = countMap[set.id] ?: 0
                    val shape = RoundedCornerShape(28.dp)
                    Column(
                        settle()
                            .fillMaxWidth()
                            .posterClickable(shape, { viewModel.editWorldSet(set) }, { pendingDelete = set })
                            .iceSurface(set.id)
                            .border(1.dp, Color.White.copy(alpha = 0.32f), shape)
                            .padding(18.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(26.dp), tint = Color.White)
                        Text(
                            set.name,
                            Modifier.padding(top = 64.dp),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            minLines = 2,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            language.pick("$count 條目", "$count 条目"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }
                item(key = "hint", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        language.pick("點擊編輯，長按刪除", "点击编辑，长按删除"),
                        settle().fillMaxWidth().padding(top = 6.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall,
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
            title = {
                DialogTitle(Icons.Default.AutoAwesome, language.pick("由 AI 整理匯入", "由 AI 整理汇入"))
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        language.pick("上傳文件後，AI 將自動拆解為世界設定條目並建立關鍵詞。", "上传文件后，AI 将自动拆解为世界设定条目并建立关键词。"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(Modifier.fillMaxWidth().icePanel(RoundedCornerShape(20.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Icons.Default.Description)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(pendingImportName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(3.dp))
                            Row {
                                Text("$kb KB · 預估 AI 呼叫 ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${calls} 次", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.importDocument(uri, ImportTarget.WORLD_SET)
                        pendingImportUri = null
                    },
                    shape = appButtonShape(),
                ) { Text(language.pick("開始匯入", "开始汇入")) }
            },
            dismissButton = {
                TextButton(onClick = { pendingImportUri = null }) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            },
        )
    }

    if (showTemplates) {
        val templateIcons = listOf(Icons.Default.Castle, Icons.Default.LocationCity, Icons.Default.RocketLaunch, Icons.Default.Shield,
            Icons.Default.AutoStories, Icons.Default.Map, Icons.Default.Landscape, Icons.Default.LocalFlorist)
        AppDialog(
            onDismissRequest = { showTemplates = false },
            title = {
                DialogTitle(Icons.Default.AutoAwesome, language.pick("從模板建立", "从模板建立"))
            },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    templates.forEachIndexed { index, template ->
                        val shape = RoundedCornerShape(20.dp)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .icePanel(shape)
                                .clippedClickable(shape) {
                                    viewModel.createWorldTemplate(template)
                                    showTemplates = false
                                }
                                .heightIn(min = 60.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(templateIcons.getOrElse(index) { Icons.Default.AutoAwesome }, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(14.dp))
                            Text(template.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showTemplates = false }) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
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
        floatingActionButton = {
            if (worldSet != null) {
                FloatingAdd(language.pick("新增條目", "新增条目")) { editingEntry = null; showEntryDialog = true }
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            contentPadding = PaddingValues(start = 20.dp, top = 4.dp, end = 20.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            item {
                IceGroup {
                    Column {
                        FieldLabel(language.pick("名稱", "名称"))
                        OutlinedTextField(
                            name,
                            { name = it },
                            Modifier.fillMaxWidth(),
                            placeholder = { Text(language.pick("設定集名稱", "设定集名称")) },
                            singleLine = true,
                            shape = appFieldShape(), colors = appFieldColors(),
                        )
                    }
                    Column {
                        FieldLabel(language.pick("世界概要", "世界概要"))
                        OutlinedTextField(
                            overview,
                            { overview = it },
                            Modifier.fillMaxWidth(),
                            placeholder = { Text(language.pick("一句話概括", "一句话概括")) },
                            minLines = 3,
                            shape = appFieldShape(), colors = appFieldColors(),
                        )
                        Text(
                            language.pick(
                                "包含：時代與科技水準、主要舞台與關鍵地點、核心衝突、主要勢力/陣營、力量/資源體系、社會規則或禁忌、角色相關重大歷史事件。",
                                "包含：时代与科技水平、主要舞台与关键地点、核心冲突、主要势力/阵营、力量/资源体系、社会规则或禁忌、角色相关重大历史事件。",
                            ),
                            Modifier.padding(start = 4.dp, top = 6.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(language.pick("掃描訊息數", "扫描消息数"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                language.pick("每次生成掃描最近 N 則訊息（1～100）", "每次生成扫描最近 N 则消息（1～100）"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        IceStepper(
                            depth,
                            onMinus = { depth = ((depth.toIntOrNull() ?: 10) - 1).coerceIn(1, 100).toString() },
                            onPlus = { depth = ((depth.toIntOrNull() ?: 10) + 1).coerceIn(1, 100).toString() },
                        )
                    }
                }
            }
            item { SectionTitle(language.pick("條目", "条目"), badge = "${entries.size}") }
            if (worldSet == null) item { Text(language.pick("正在建立設定集...", "正在建立设定集..."), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            itemsIndexed(entries, key = { _, it -> it.id }) { index, entry ->
                ItemCard(settle(), onClick = { editingEntry = entry; showEntryDialog = true }, onLongClick = { pendingEntryDelete = entry }, shape = stackedShape(index, entries.size)) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(entry.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val keywords = jsonStrings(entry.keywordsJson)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                keywords.take(3).forEach { StatusChip(it, MaterialTheme.colorScheme.primary) }
                                if (entry.alwaysInclude) StatusChip(language.pick("每次附加", "每次附加"), icon = Icons.Default.PushPin)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            if (entry.enabled) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            null,
                            Modifier.size(20.dp),
                            tint = if (entry.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        )
                    }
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
        title = {
            Text(
                if (entry == null) language.pick("新增條目", "新增条目") else language.pick("編輯條目", "编辑条目"),
            )
        },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                DialogField(
                    label = language.pick("標題", "标题"),
                    required = true,
                ) {
                    OutlinedTextField(
                        title, { title = it },
                        Modifier.fillMaxWidth(),
                        placeholder = { Text(language.pick("例如：月蝕儀式", "例如：月蚀仪式"), style = MaterialTheme.typography.bodyMedium) },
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
                        placeholder = { Text(language.pick("銀湖, 儀式", "银湖, 仪式"), style = MaterialTheme.typography.bodyMedium) },
                        singleLine = true,
                        shape = appFieldShape(), colors = appFieldColors(),
                    )
                }
                DialogField(
                    label = language.pick("內容", "内容"),
                    required = true,
                    hint = language.pick("命中關鍵詞時附加給 AI 的世界知識……", "命中关键词时附加给 AI 的世界知识……"),
                ) {
                    OutlinedTextField(
                        content, { content = it },
                        Modifier.fillMaxWidth(),
                        placeholder = { Text(language.pick("命中關鍵詞時附加給 AI 的世界知識……", "命中关键词时附加给 AI 的世界知识……"), style = MaterialTheme.typography.bodyMedium) },
                        minLines = 4,
                        shape = appFieldShape(), colors = appFieldColors(),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(language.pick("每次送出時附加", "每次送出时附加"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(language.pick("不掃描關鍵詞，永遠注入", "不扫描关键词，永远注入"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(always, { always = it }, colors = minimalSwitchColors())
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(language.pick("啟用", "启用"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(language.pick("關閉後此條目不會被觸發", "关闭后此条目不会被触发"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(enabled, { enabled = it }, colors = minimalSwitchColors())
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(entry?.id, title, keys, content, always, enabled) },
                shape = appButtonShape(),
            ) { Text(language.pick("儲存條目", "保存条目")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(language.pick("取消", "取消"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        },
    )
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
        hint?.let { Text(it, Modifier.padding(start = 4.dp, top = 4.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** 加減步進器，兩側按鈕各 48dp。 */
@Composable
internal fun IceStepper(value: String, onMinus: () -> Unit, onPlus: () -> Unit, minusEnabled: Boolean = true, plusEnabled: Boolean = true) {
    Row(Modifier.icePanel(CircleShape), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onMinus, Modifier.size(48.dp), minusEnabled, contentPadding = PaddingValues(0.dp)) { Text("−", style = MaterialTheme.typography.titleLarge) }
        Text(
            value,
            Modifier.widthIn(min = 34.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        TextButton(onPlus, Modifier.size(48.dp), plusEnabled, contentPadding = PaddingValues(0.dp)) { Text("+", style = MaterialTheme.typography.titleLarge) }
    }
}
