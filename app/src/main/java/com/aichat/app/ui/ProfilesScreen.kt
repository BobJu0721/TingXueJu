package com.aichat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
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

/** 角色頁＝人物表：姓名大字、簡介兩行、右側「聊天」。 */
@Composable
internal fun ProfilesScreen(viewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, type: ProfileType, language: AppLanguage, showBottomBar: Boolean = true) =
    WithSpine(showBottomBar && type == ProfileType.CHARACTER, Screen.CHARACTERS, language, onRootSelected) {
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
                LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(profiles, key = { it.id }) { profile -> ProfileRow(profile, type == ProfileType.CHARACTER, viewModel, language, settle()) }
                    if (type == ProfileType.CHARACTER) {
                        item(key = "hint") {
                            Note(
                                language.pick("支援匯入 TXT / JSON / DOCX 角色卡", "支援导入 TXT / JSON / DOCX 角色卡"),
                                settle().padding(horizontal = PageMargin, vertical = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }

@Composable
internal fun ProfileRow(profile: ProfileEntity, canChat: Boolean, viewModel: ProfilesViewModel, language: AppLanguage, modifier: Modifier = Modifier) {
    var pendingDelete by remember { mutableStateOf(false) }
    Entry(modifier, onClick = { viewModel.editProfile(profile) }, onLongClick = { pendingDelete = true }, verticalPadding = if (canChat) 18 else 14) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                profile.name,
                Modifier.weight(1f),
                fontFamily = BookSerif,
                fontSize = if (canChat) 25.sp else 19.sp,
                lineHeight = if (canChat) 37.sp else 29.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (canChat) TextAction(language.pick("聊天", "聊天"), { viewModel.startChat(profile.id) })
        }
        if (profile.summary.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                profile.summary,
                fontSize = 15.sp,
                lineHeight = 25.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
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
                .padding(horizontal = PageMargin, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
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
            val rule = MaterialTheme.colorScheme.primary
            Text(
                exampleText,
                Modifier
                    .fillMaxWidth()
                    .drawBehind { drawLine(rule, Offset(1.dp.toPx(), 0f), Offset(1.dp.toPx(), size.height), 2.dp.toPx()) }
                    .padding(start = 14.dp, top = 2.dp, bottom = 2.dp),
                fontFamily = BookSerif,
                fontSize = 15.sp,
                lineHeight = 26.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        PaperField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder,
            minLines = minLines,
            maxLines = if (minLines == 1) 1 else 8,
        )
    }
}
