package com.aichat.app.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.ui.theme.*

/** 角色頁＝一排懸著的腰牌，每位角色一塊。 */
@Composable
internal fun ProfilesScreen(viewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, type: ProfileType, language: AppLanguage, showBottomBar: Boolean = true) =
    WithSword(showBottomBar && type == ProfileType.CHARACTER, Screen.CHARACTERS, language, onRootSelected) {
        val profiles by (if (type == ProfileType.CHARACTER) viewModel.characters else viewModel.personas).collectAsStateWithLifecycle()
        val importTarget = if (type == ProfileType.CHARACTER) ImportTarget.CHARACTER else ImportTarget.PERSONA
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { viewModel.importDocument(it, importTarget) } }
        val title = if (type == ProfileType.CHARACTER) language.pick("角色", "角色") else "Persona"
        val countLabel = if (type == ProfileType.CHARACTER) language.pick("${profiles.size} 位角色", "${profiles.size} 位角色") else "${profiles.size} 個"
        Scaffold(
            containerColor = Color.Transparent,
            topBar = { LargeTitleHeader(title, if (profiles.isEmpty()) null else countLabel) },
            bottomBar = {
                BottomActionBar(rod = false) {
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
                LazyVerticalGrid(
                    GridCells.Fixed(if (type == ProfileType.CHARACTER) 2 else 1),
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = PageMargin, end = PageMargin, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    itemsIndexed(profiles, key = { _, it -> it.id }) { index, profile -> ProfileRow(profile, type == ProfileType.CHARACTER, viewModel, language, index, settle()) }
                    if (type == ProfileType.CHARACTER) {
                        item(key = "hint", span = { GridItemSpan(maxLineSpan) }) {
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
        WaistToken(modifier, profile, language, { viewModel.editProfile(profile) }, { pendingDelete = true }, { viewModel.startChat(profile.id) })
    } else {
        PersonaSlip(modifier, profile, index, { viewModel.editProfile(profile) }, { pendingDelete = true })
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

/** 腰牌：編繩穿過銅孔垂下，牌面刻名，下緣是簡介與「聊天」。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WaistToken(modifier: Modifier, profile: ProfileEntity, language: AppLanguage, onEdit: () -> Unit, onDelete: () -> Unit, onChat: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val cloth = clothColor(profile.id)
    val source = remember { MutableInteractionSource() }
    val chat = remember { MutableInteractionSource() }
    Column(
        modifier
            .padding(bottom = 18.dp)
            .fillMaxWidth()
            .hanging(source)
            .drawWithCache {
                val drop = TokenCord.toPx()
                val board = Size(size.width, size.height - drop)
                val corner = 16.dp.toPx()
                val path = notchedPath(board, corner)
                val rim = notchedPath(board, corner, 5.dp.toPx())
                val hole = Offset(size.width / 2, drop + 15.dp.toPx())
                val knot = 5.dp.toPx()
                onDrawBehind {
                    // 編繩從上方垂下，在牌口打一個結。
                    val cord = 2.5.dp.toPx()
                    listOf(-1f, 1f).forEach { drawLine(scheme.cord, Offset(hole.x + it * knot * 0.6f, 0f), Offset(hole.x, drop - knot), cord) }
                    drawLine(scheme.cord, Offset(hole.x, drop - knot), hole, cord * 1.6f)
                    translate(top = drop) {
                        drawPath(path, cloth)
                        drawPath(path, Brass, style = Stroke(2.5.dp.toPx()))
                        drawPath(rim, Brass.copy(alpha = 0.55f), style = Stroke(1.dp.toPx()))
                    }
                    drawCircle(Brass, 8.dp.toPx(), hole)
                    drawCircle(scheme.background, 4.5.dp.toPx(), hole)
                    drawLine(scheme.cord, Offset(hole.x, drop - knot), Offset(hole.x, hole.y), cord * 1.4f)
                    drawCircle(scheme.cord, knot, Offset(hole.x, drop - knot))
                }
            }
            .padding(top = TokenCord)
            .combinedClickable(source, LocalIndication.current, onClick = onEdit, onLongClick = onDelete)
            .padding(start = 14.dp, end = 14.dp, top = 34.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().heightIn(min = 136.dp), contentAlignment = Alignment.Center) {
            if (fitsVertical(profile.name)) VerticalText(profile.name, when { profile.name.length <= 3 -> 32; profile.name.length == 4 -> 26; else -> 22 }, 5, 2, color = OnCloth)
            else Block(profile.name, 23, color = OnCloth, maxLines = 3, align = TextAlign.Center)
        }
        Text(
            profile.summary, Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp), fontFamily = Songti, fontSize = 14.sp, lineHeight = 21.sp,
            color = OnCloth.copy(alpha = 0.9f), minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
        )
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .sink(chat, 0.04f)
                .clip(ButtonNotch)
                .plaque(scheme.paper, Brass, corner = 8.dp)
                .clickable(chat, LocalIndication.current, role = Role.Button, onClick = onChat)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) { Block(language.pick("聊天", "聊天"), 17, color = PaperInk) }
    }
}

private val TokenCord = 24.dp

/** 名刺：一片竹簡，編繩綁在右緣，寫名稱與一行簡介。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PersonaSlip(modifier: Modifier, profile: ProfileEntity, index: Int, onEdit: () -> Unit, onDelete: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val source = remember { MutableInteractionSource() }
    Row(
        modifier
            .padding(bottom = 6.dp)
            .fillMaxWidth()
            .sink(source, 0.015f)
            .bambooSlip(scheme.userPanel, scheme.bamboo, scheme.cord, scheme.bamboo.copy(alpha = 0.6f))
            .combinedClickable(source, LocalIndication.current, onClick = onEdit, onLongClick = onDelete)
            .heightIn(min = 64.dp)
            .padding(start = 14.dp, end = 26.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Annot(indexLabel(index), Modifier.widthIn(min = 26.dp), size = 16, color = scheme.mark, weight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Block(profile.name, 18, maxLines = 2)
            if (profile.summary.isNotBlank()) Annot(profile.summary, size = 14)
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
                    .plaque(MaterialTheme.colorScheme.primaryContainer, corner = 10.dp, strip = MaterialTheme.colorScheme.primary)
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
                fontSize = 15.sp,
                lineHeight = 25.sp,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        InkField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder,
            minLines = minLines,
            maxLines = if (minLines == 1) 1 else 8,
        )
    }
}
