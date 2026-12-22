package com.aichat.app.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.Hearth

/** 角色牆：兩欄磚，新增與匯入固定在底部。 */
@Composable
internal fun ProfilesScreen(viewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, type: ProfileType, language: AppLanguage, showBottomBar: Boolean = true) {
    val profiles by (if (type == ProfileType.CHARACTER) viewModel.characters else viewModel.personas).collectAsStateWithLifecycle()
    val importTarget = if (type == ProfileType.CHARACTER) ImportTarget.CHARACTER else ImportTarget.PERSONA
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { viewModel.importDocument(it, importTarget) } }
    val title = if (type == ProfileType.CHARACTER) language.pick("角色", "角色") else "Persona"
    val countLabel = if (type == ProfileType.CHARACTER) language.pick("${profiles.size} 位角色", "${profiles.size} 位角色") else language.pick("${profiles.size} 個", "${profiles.size} 个")
    val rows = remember(profiles) { profiles.chunked(2) }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { LargeTitleHeader(title = title, countText = if (profiles.isEmpty()) null else countLabel) },
        bottomBar = {
            Column {
                BottomActionBar(root = true) {
                    SecondaryAction(language.pick("匯入文件", "导入文件"), { launcher.launch(DOCUMENT_TYPES) }, Modifier.weight(1f), icon = Icons.Default.UploadFile)
                    PrimaryAction(language.pick("新增$title", "新增$title"), { viewModel.newProfile(type) }, Modifier.weight(1f), icon = Icons.Default.PersonAdd)
                }
                if (showBottomBar && type == ProfileType.CHARACTER) RootBottomBar(Screen.CHARACTERS, language, onRootSelected)
            }
        },
    ) { padding ->
        if (profiles.isEmpty()) {
            EmptyState(
                language.pick("還沒有$title", "还没有$title"),
                language.pick("用下方按鈕手動建立，或從 TXT、JSON、DOCX 文件交給 AI 整理。", "用下方按钮手动建立，或从 TXT、JSON、DOCX 文件交给 AI 整理。"),
                Modifier.padding(padding),
                icon = Icons.Default.Person,
            )
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
            ) {
                itemsIndexed(rows, key = { _, row -> row.first().id }) { index, row ->
                    Row(settle().fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                        row.forEachIndexed { column, profile ->
                            ProfileRow(profile, type == ProfileType.CHARACTER, viewModel, language, Modifier.weight(1f).fillMaxHeight(), wallTone(index * 2 + column))
                        }
                        // 落單的一格維持半寬，不拉成整列。
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                if (type == ProfileType.CHARACTER) {
                    item(key = "hint") {
                        HText(
                            language.pick("支援匯入 TXT / JSON / DOCX 角色卡", "支援导入 TXT / JSON / DOCX 角色卡"), 13,
                            settle().fillMaxWidth().padding(top = 2.dp), weight = FontWeight.Medium, align = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

/** 單一角色或 Persona 的磚：大字首字、名字、簡介；可聊天時底部是整寬的聊天鈕。 */
@Composable
internal fun ProfileRow(
    profile: ProfileEntity,
    canChat: Boolean,
    viewModel: ProfilesViewModel,
    language: AppLanguage,
    modifier: Modifier = Modifier.fillMaxWidth(),
    tone: Tone = plainTone(),
) {
    var pendingDelete by remember { mutableStateOf(false) }
    Tile(
        modifier, tone, { viewModel.editProfile(profile) }, { pendingDelete = true },
        padding = PaddingValues(10.dp), verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 10.dp)) {
            HText(profile.name.trim().take(1).ifEmpty { "?" }, if (canChat) 52 else 38, weight = FontWeight.Black, line = 1.15f, maxLines = 1)
            HText(profile.name, 20, Modifier.padding(top = 10.dp), weight = FontWeight.Black, maxLines = 2)
            if (profile.summary.isNotBlank()) {
                HText(profile.summary, 13, Modifier.padding(top = 3.dp), weight = FontWeight.Medium, maxLines = 2)
            }
        }
        val source = remember { MutableInteractionSource() }
        if (canChat) Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .sink(source)
                .clip(Hearth.BlockShape)
                .background(tone.content)
                .clickable(source, LocalIndication.current, role = Role.Button) { viewModel.startChat(profile.id) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Filled.Chat, language.pick("開始聊天", "开始聊天"), Modifier.size(20.dp), tint = tone.container)
            Spacer(Modifier.width(8.dp))
            HText(language.pick("聊天", "聊天"), 17, color = tone.container, maxLines = 1)
        }
    }
    if (pendingDelete) {
        DeleteConfirmDialog(
            title = if (profile.type == ProfileType.CHARACTER) language.pick("刪除角色", "删除角色") else language.pick("刪除 Persona", "删除 Persona"),
            message = profile.name,
            language = language,
            onConfirm = {
                viewModel.deleteProfile(profile)
                pendingDelete = false
            },
            onDismiss = { pendingDelete = false },
        )
    }
}

/** 角色編輯：分成「門面／內在／開口」三塊磚，儲存固定在底部。 */
@Composable
internal fun ProfileEditScreen(viewModel: ProfilesViewModel, language: AppLanguage, onBack: () -> Unit) {
    val source by viewModel.editingProfile.collectAsStateWithLifecycle()
    val draft = source ?: return
    var name by remember { mutableStateOf(draft.name) }
    var summary by remember { mutableStateOf(draft.summary) }
    var personality by remember { mutableStateOf(draft.personality) }
    var background by remember { mutableStateOf(draft.background) }
    var examples by remember { mutableStateOf(draft.exampleDialogue) }
    var greeting by remember { mutableStateOf(draft.greeting) }
    var alternates by remember { mutableStateOf(draft.alternateGreetings.joinToString("\n")) }
    var instructions by remember { mutableStateOf(draft.extraInstructions) }
    val isCharacter = draft.type == ProfileType.CHARACTER
    val title = if (isCharacter) language.pick("編輯角色", "编辑角色") else language.pick("編輯 Persona", "编辑 Persona")
    val demoLabel = language.pick("示範", "示范")
    val saveLabel = if (isCharacter) language.pick("儲存角色", "保存角色") else language.pick("儲存 Persona", "保存 Persona")
    fun saveIt() {
        viewModel.saveProfile(ProfileDraft(draft.id, draft.type, name, summary, personality, background, examples, greeting, alternates.lines().filter(String::isNotBlank), instructions))
    }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { PageTopBar(title, language, onBack) },
        bottomBar = {
            BottomActionBar {
                PrimaryAction(saveLabel, { saveIt() }, Modifier.weight(1f).heightIn(min = 60.dp), icon = Icons.Default.Check)
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = Hearth.Edge, end = Hearth.Edge, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
        ) {
            Tile(Modifier.fillMaxWidth(), pineTone(), padding = PaddingValues(horizontal = 22.dp, vertical = 16.dp)) {
                HText(name.trim().take(1).ifEmpty { "?" }, 60, weight = FontWeight.Black, line = 1.15f, maxLines = 1)
            }
            FieldGroup {
                FieldBlock(
                    label = language.pick("名稱", "名称"),
                    value = name,
                    onValueChange = { name = it },
                    placeholder = language.pick("例如：艾莉亞、本人、第三人稱旁白", "例如：艾莉亚、本人、第三人称旁白"),
                    required = true,
                )
                FieldBlock(
                    label = language.pick("簡介", "简介"),
                    value = summary,
                    onValueChange = { summary = it },
                    placeholder = language.pick("一句話描述這個角色", "一句话描述这个角色"),
                    demoLabel = demoLabel,
                    exampleText = language.pick("一名尋找失落城市的旅行學者。", "一名寻找失落城市的旅行学者。"),
                )
            }
            FieldGroup {
                FieldBlock(
                    label = language.pick("個性", "个性"),
                    value = personality,
                    onValueChange = { personality = it },
                    placeholder = language.pick("她／他是什麼樣的人？", "她／他是什么样的人？"),
                    minLines = 3,
                    demoLabel = demoLabel,
                    exampleText = language.pick("冷靜、觀察敏銳，面對熟人會偶爾開玩笑。", "冷静、观察敏锐，面对熟人会偶尔开玩笑。"),
                )
                FieldBlock(
                    label = language.pick("背景", "背景"),
                    value = background,
                    onValueChange = { background = it },
                    placeholder = language.pick("出身、經歷與動機", "出身、经历与动机"),
                    minLines = 4,
                    demoLabel = demoLabel,
                    exampleText = language.pick("銀湖村的遊俠，十年前村子遭蝕影襲擊後獨自踏上旅途。", "银湖村的游侠，十年前村子遭蚀影袭击后独自踏上旅途。"),
                )
            }
            FieldGroup {
                FieldBlock(
                    label = language.pick("範例對話", "范例对话"),
                    value = examples,
                    onValueChange = { examples = it },
                    placeholder = language.pick("示範語氣與格式，使用 {{user}} 與 {{char}}", "示范语气与格式，使用 {{user}} 与 {{char}}"),
                    minLines = 3,
                    demoLabel = demoLabel,
                    exampleText = language.pick(
                        "{{user}}: 妳害怕月蝕嗎？\n{{char}}: *她的手停在弓弦上。*「自從那夜之後，我只信我看過的影子。」",
                        "{{user}}: 你害怕月蚀吗？\n{{char}}: *她的手停在弓弦上。*「自从那夜之后，我只信我看过的影子。」",
                    ),
                )
                FieldBlock(
                    label = language.pick("開場白", "开场白"),
                    value = greeting,
                    onValueChange = { greeting = it },
                    placeholder = language.pick("第一則 AI 訊息", "第一则 AI 消息"),
                    minLines = 3,
                    demoLabel = demoLabel,
                    exampleText = language.pick("*銀湖的霧氣緩緩散開……*「旅人，你終於來了。」", "*银湖的雾气缓缓散开……*「旅人，你终于来了。」"),
                )
                FieldBlock(
                    label = language.pick("替代開場白", "替代开场白"),
                    value = alternates,
                    onValueChange = { alternates = it },
                    placeholder = language.pick("每行一個替代版本", "每行一个替代版本"),
                    minLines = 3,
                )
                FieldBlock(
                    label = language.pick("額外指示", "额外指示"),
                    value = instructions,
                    onValueChange = { instructions = it },
                    placeholder = language.pick("給 AI 的系統級提示（選填）", "给 AI 的系统级提示（选填）"),
                    minLines = 2,
                )
            }
        }
    }
}

@Composable
private fun FieldGroup(content: @Composable ColumnScope.() -> Unit) =
    Tile(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)

@Composable
private fun FieldBlock(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minLines: Int = 1,
    required: Boolean = false,
    exampleText: String? = null,
    demoLabel: String = "示範",
) {
    var showExample by remember { mutableStateOf(false) }
    Column {
        FieldLabel(label, required, if (exampleText != null) demoLabel else null) { showExample = !showExample }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { HText(placeholder, 15, weight = FontWeight.Normal) },
            minLines = minLines,
            maxLines = if (minLines == 1) 1 else 8,
            shape = appFieldShape(), colors = appFieldColors(),
        )
        if (showExample && exampleText != null) {
            Tile(Modifier.fillMaxWidth().padding(top = 8.dp), iceTone(), shape = Hearth.BlockShape, padding = PaddingValues(14.dp)) {
                HText(exampleText, 14, weight = FontWeight.Medium)
            }
        }
    }
}
