package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.background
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
import com.aichat.app.ui.theme.*

/** 角色頁＝識別證：每位角色一張橫式證件卡。 */
@Composable
internal fun ProfilesScreen(viewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, type: ProfileType, language: AppLanguage, showBottomBar: Boolean = true) =
    WithDeck(showBottomBar && type == ProfileType.CHARACTER, Screen.CHARACTERS, language, onRootSelected) {
        val profiles by (if (type == ProfileType.CHARACTER) viewModel.characters else viewModel.personas).collectAsStateWithLifecycle()
        val importTarget = if (type == ProfileType.CHARACTER) ImportTarget.CHARACTER else ImportTarget.PERSONA
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { viewModel.importDocument(it, importTarget) } }
        val title = if (type == ProfileType.CHARACTER) language.pick("角色", "角色") else "Persona"
        val countLabel = if (type == ProfileType.CHARACTER) language.pick("${profiles.size} 位角色", "${profiles.size} 位角色") else "${profiles.size} 個"
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { LargeTitleHeader(title, if (profiles.isEmpty()) null else countLabel) },
            bottomBar = {
                BottomActionBar {
                    SecondaryAction(language.pick("匯入文件", "导入文件"), { launcher.launch(DOCUMENT_TYPES) }, Modifier.weight(1f))
                    PrimaryAction(language.pick("新增$title", "新增$title"), { viewModel.newProfile(type) }, Modifier.weight(1f))
                }
            },
        ) { padding ->
            if (profiles.isEmpty()) {
                EmptyState(
                    language.pick("還沒有$title", "还没有$title"),
                    language.pick("按下方「新增$title」手動建立，或從 TXT、JSON、DOCX 文件交給 AI 整理。", "按下方「新增$title」手动建立，或从 TXT、JSON、DOCX 文件交给 AI 整理。"),
                    Modifier.padding(padding),
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 24.dp),
                ) {
                    itemsIndexed(profiles, key = { _, it -> it.id }) { index, profile -> ProfileRow(profile, type == ProfileType.CHARACTER, viewModel, language, index, settle()) }
                    if (type == ProfileType.CHARACTER) {
                        item(key = "hint") {
                            Note(
                                language.pick("支援匯入 TXT / JSON / DOCX 角色卡", "支援导入 TXT / JSON / DOCX 角色卡"),
                                settle().padding(vertical = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }

@Composable
internal fun ProfileRow(profile: ProfileEntity, canChat: Boolean, viewModel: ProfilesViewModel, language: AppLanguage, index: Int, modifier: Modifier = Modifier) {
    var pendingDelete by remember { mutableStateOf(false) }
    if (canChat) {
        IdCard(modifier, profile, index, language, { viewModel.editProfile(profile) }, { pendingDelete = true }, { viewModel.startChat(profile.id) })
    } else {
        PersonaSlot(modifier, profile, index, { viewModel.editProfile(profile) }, { pendingDelete = true })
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

/** 證件卡：左側首字方塊當照片，中間編號、姓名、簡介，右側直排的「聊天」鈕。 */
@Composable
private fun IdCard(modifier: Modifier, profile: ProfileEntity, index: Int, language: AppLanguage, onEdit: () -> Unit, onDelete: () -> Unit, onChat: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    CutPanel(
        modifier.padding(bottom = 12.dp), onClick = onEdit, onLongClick = onDelete, cut = 22.dp,
        line = scheme.outline, padding = PaddingValues(0.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().background(scheme.surfaceVariant).padding(start = 14.dp, end = 32.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MonoText(indexLabel(index), color = scheme.onBackground, weight = FontWeight.Bold)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f).height(1.dp).background(scheme.outline))
        }
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            GlyphBlock(profile.name, profile.id, 76.dp)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Block(profile.name, 21, maxLines = 2)
                if (profile.summary.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        profile.summary, fontSize = 14.sp, lineHeight = 21.sp, color = scheme.onSurfaceVariant,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            SecondaryAction(language.pick("聊天", "聊天"), onChat, minHeight = 52.dp)
        }
    }
}

/** 插在槽裡的薄卡：端子、編號、名稱、一行簡介。 */
@Composable
private fun PersonaSlot(modifier: Modifier, profile: ProfileEntity, index: Int, onEdit: () -> Unit, onDelete: () -> Unit) {
    CutPanel(modifier.padding(bottom = 6.dp), onClick = onEdit, onLongClick = onDelete, cut = 12.dp, padding = PaddingValues(0.dp)) {
        Row(Modifier.height(IntrinsicSize.Min).heightIn(min = 60.dp), verticalAlignment = Alignment.CenterVertically) {
            Port(Modifier.fillMaxHeight())
            MonoText(indexLabel(index), Modifier.padding(start = 12.dp), size = 14)
            Column(Modifier.weight(1f).padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 10.dp)) {
                Block(profile.name, 17, maxLines = 2)
                if (profile.summary.isNotBlank()) Text(
                    profile.summary, fontSize = 14.sp, lineHeight = 21.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(title, language, onBack, actions = { BarAction(Icons.Default.Check, language.pick("儲存", "保存")) { saveIt() } }) },
        bottomBar = { BottomActionBar { PrimaryAction(saveLabel, { saveIt() }, Modifier.fillMaxWidth()) } },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = PageMargin, end = PageMargin, bottom = 28.dp),
        ) {
            FormSection(0, language.pick("身分", "身份")) {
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
            FormSection(1, language.pick("人物", "人物")) {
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
            FormSection(2, language.pick("台詞", "台词")) {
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
            }
            FormSection(3, language.pick("系統", "系统")) {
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
    LabeledField(
        label,
        required = required,
        action = demoLabel.takeIf { exampleText != null },
        onAction = { showExample = !showExample },
    ) {
        if (showExample && exampleText != null) {
            Text(
                exampleText,
                Modifier
                    .padding(bottom = 10.dp)
                    .fillMaxWidth()
                    .cutPanel(MaterialTheme.colorScheme.primaryContainer, topEnd = 10.dp, strip = MaterialTheme.colorScheme.primary)
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                fontSize = 15.sp,
                lineHeight = 25.sp,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        NeonField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder,
            minLines = minLines,
            maxLines = if (minLines == 1) 1 else 8,
        )
    }
}
