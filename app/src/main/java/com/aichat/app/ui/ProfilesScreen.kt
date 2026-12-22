package com.aichat.app.ui

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@Composable
internal fun ProfilesScreen(viewModel: ProfilesViewModel, onRootSelected: (Screen) -> Unit, type: ProfileType, language: AppLanguage, showBottomBar: Boolean = true) {
    val profiles by (if (type == ProfileType.CHARACTER) viewModel.characters else viewModel.personas).collectAsStateWithLifecycle()
    val importTarget = if (type == ProfileType.CHARACTER) ImportTarget.CHARACTER else ImportTarget.PERSONA
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { viewModel.importDocument(it, importTarget) } }
    val title = if (type == ProfileType.CHARACTER) language.pick("角色", "角色") else "Persona"
    val countLabel = if (type == ProfileType.CHARACTER) language.pick("${profiles.size} 位角色", "${profiles.size} 位角色") else "${profiles.size} 個"
    val addLabel = language.pick("新增$title", "新增$title")
    val inset = LocalFloatingBarInset.current
    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            LargeTitleHeader(
                title = title,
                countText = if (profiles.isEmpty()) null else countLabel,
                importAction = { launcher.launch(DOCUMENT_TYPES) },
                importDescription = language.pick("匯入文件", "导入文件"),
            )
        },
        floatingActionButton = {
            if (profiles.isEmpty()) FloatingAdd(addLabel, Modifier.padding(bottom = inset, end = 4.dp)) { viewModel.newProfile(type) }
        },
        bottomBar = { if (showBottomBar && type == ProfileType.CHARACTER) RootBottomBar(Screen.CHARACTERS, language, onSelect = onRootSelected) },
    ) { padding ->
        if (profiles.isEmpty()) {
            EmptyState(
                language.pick("還沒有$title", "还没有$title"),
                language.pick("按右下角＋手動建立，或從右上角匯入 TXT、JSON、DOCX 文件交給 AI 整理。", "按右下角＋手动建立，或从右上角导入 TXT、JSON、DOCX 文件交给 AI 整理。"),
                Modifier.padding(padding).padding(bottom = inset),
                icon = Icons.Default.TheaterComedy,
            )
        } else {
            CharacterDeck(profiles, type == ProfileType.CHARACTER, viewModel, language, addLabel, { viewModel.newProfile(type) },
                Modifier.fillMaxSize().padding(padding).padding(bottom = inset))
        }
    }
}

/** 海報牌組：一次看一位，左右翻；底部縮圖列用來快速跳到其他角色。 */
@Composable
private fun CharacterDeck(
    profiles: List<ProfileEntity>,
    canChat: Boolean,
    viewModel: ProfilesViewModel,
    language: AppLanguage,
    addLabel: String,
    onAdd: () -> Unit,
    modifier: Modifier,
) {
    val pager = rememberPagerState { profiles.size }
    val strip = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var pendingDelete by remember { mutableStateOf<ProfileEntity?>(null) }
    LaunchedEffect(pager.settledPage) { strip.animateScrollToItem(pager.settledPage) }
    BoxWithConstraints(modifier) {
        // 縮圖列固定留在拇指可及的底部；螢幕太矮時整頁改為可捲動。
        val posterHeight = (maxHeight - 108.dp).coerceIn(340.dp, 640.dp)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            HorizontalPager(
                state = pager,
                modifier = Modifier.fillMaxWidth().height(posterHeight),
                contentPadding = PaddingValues(horizontal = 34.dp),
                pageSpacing = 12.dp,
                key = { profiles.getOrNull(it)?.id ?: it },
            ) { page ->
                profiles.getOrNull(page)?.let { profile ->
                    CharacterPoster(
                        profile, canChat, language,
                        onEdit = { viewModel.editProfile(profile) },
                        onChat = { viewModel.startChat(profile.id) },
                        onLongClick = { pendingDelete = profile },
                        drift = { page - pager.currentPage - pager.currentPageOffsetFraction },
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            val away = ((pager.currentPage - page) + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                            scaleX = 1f - 0.05f * away
                            scaleY = 1f - 0.08f * away
                        },
                    )
                }
            }
            val ring = MaterialTheme.colorScheme.primary
            LazyRow(
                state = strip,
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp).drawWithContent {
                    drawContent()
                    // 整列只有一個選取框，跟著翻頁在縮圖之間滑動。
                    val layout = strip.layoutInfo
                    val first = layout.visibleItemsInfo.firstOrNull { it.index < profiles.size } ?: return@drawWithContent
                    val line = 2.dp.toPx()
                    val stride = first.size + layout.mainAxisItemSpacing
                    val x = first.offset - layout.viewportStartOffset + (pager.currentPage + pager.currentPageOffsetFraction - first.index) * stride
                    drawRoundRect(
                        ring, Offset(x + line / 2, (size.height - first.size + line) / 2), Size(first.size - line, first.size - line),
                        CornerRadius(20.dp.toPx()), Stroke(line),
                    )
                },
                contentPadding = PaddingValues(horizontal = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                itemsIndexed(profiles, key = { _, it -> it.id }) { index, profile ->
                    val shape = RoundedCornerShape(21.dp)
                    Box(
                        Modifier
                            .size(62.dp)
                            .clippedClickable(shape) { scope.launch { pager.animateScrollToPage(index) } }
                            .semantics { contentDescription = language.pick("看${profile.name}", "看${profile.name}") },
                        contentAlignment = Alignment.Center,
                    ) { AvatarCircle(profile.name, profile.id, size = 52.dp) }
                }
                item(key = "add") { BarAction(Icons.Default.Add, addLabel, onAdd) }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
    pendingDelete?.let { profile -> ProfileDeleteDialog(profile, viewModel, language) { pendingDelete = null } }
}

@Composable
private fun CharacterPoster(
    profile: ProfileEntity,
    canChat: Boolean,
    language: AppLanguage,
    onEdit: () -> Unit,
    onChat: () -> Unit,
    onLongClick: () -> Unit,
    drift: () -> Float,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(36.dp)
    BoxWithConstraints(
        modifier
            .posterClickable(shape, onEdit, onLongClick)
            .iceSurface(profile.id)
            .border(1.dp, Color.White.copy(alpha = 0.32f), shape),
    ) {
        if (maxHeight > 420.dp) PosterLetter(profile.name, maxHeight, Modifier.align(Alignment.TopCenter).graphicsLayer { translationX = drift().coerceIn(-1f, 1f) * 72.dp.toPx() })
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(24.dp)) {
            Text(
                profile.name,
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (profile.summary.isNotBlank()) Text(
                profile.summary,
                Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (canChat) Button(
                    onClick = onChat,
                    modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                    shape = appButtonShape(),
                    colors = ButtonDefaults.buttonColors(Color(0xFFDDF1F7), Color(0xFF0B1A24)),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, language.pick("開始聊天", "开始聊天"), Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(language.pick("聊天", "聊天"), style = MaterialTheme.typography.titleMedium)
                }
                Box(
                    Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        .clippedClickable(CircleShape, onEdit),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Default.Edit, language.pick("編輯", "编辑"), Modifier.size(22.dp), tint = Color.White) }
            }
        }
    }
}

@Composable
private fun PosterLetter(name: String, height: Dp, modifier: Modifier) {
    val size = height.value * 0.27f
    Text(
        monogram(name),
        modifier.padding(top = height * 0.07f).clearAndSetSemantics { },
        color = Color.White.copy(alpha = 0.85f),
        fontSize = size.sp,
        lineHeight = (size * 1.2f).sp,
        fontWeight = FontWeight.Thin,
    )
}

@Composable
internal fun ProfileRow(profile: ProfileEntity, canChat: Boolean, viewModel: ProfilesViewModel, language: AppLanguage, modifier: Modifier = Modifier) {
    var pendingDelete by remember { mutableStateOf(false) }
    ItemCard(modifier, onClick = { viewModel.editProfile(profile) }, onLongClick = { pendingDelete = true }) {
        Row(Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            AvatarCircle(profile.name, profile.id, size = 48.dp)
            Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(profile.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (profile.summary.isNotBlank()) Text(
                    profile.summary,
                    Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (canChat) BarAction(Icons.AutoMirrored.Filled.Chat, language.pick("開始聊天", "开始聊天")) { viewModel.startChat(profile.id) }
            else Icon(Icons.Default.ChevronRight, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.outline)
        }
    }
    if (pendingDelete) ProfileDeleteDialog(profile, viewModel, language) { pendingDelete = false }
}

@Composable
private fun ProfileDeleteDialog(profile: ProfileEntity, viewModel: ProfilesViewModel, language: AppLanguage, onClose: () -> Unit) {
    DeleteConfirmDialog(
        title = if (profile.type == ProfileType.CHARACTER) language.pick("刪除角色", "删除角色") else language.pick("刪除 Persona", "删除 Persona"),
        message = profile.name,
        language = language,
        onConfirm = {
            viewModel.deleteProfile(profile)
            onClose()
        },
        onDismiss = onClose,
    )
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
        containerColor = Color.Transparent,
        topBar = { PageTopBar(title, language, onBack, actions = { BarAction(Icons.Default.Check, language.pick("儲存", "保存")) { saveIt() } }) },
        bottomBar = {
            BottomActionBar {
                Button(
                    onClick = { saveIt() },
                    Modifier.fillMaxWidth().heightIn(min = 54.dp),
                    shape = appButtonShape(),
                ) { Text(saveLabel, style = MaterialTheme.typography.titleMedium) }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            // 即時預覽名字與冰面，讓編輯像在佈置一張海報。
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).iceSurface(draft.id ?: "new").background(Color(0x73061219)).padding(22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    monogram(name),
                    Modifier.clearAndSetSemantics { },
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                )
                Text(
                    if (isCharacter) language.pick("寫得越具體，角色越像本人。", "写得越具体，角色越像本人。")
                    else language.pick("告訴 AI 你在故事裡是誰。", "告诉 AI 你在故事里是谁。"),
                    Modifier.weight(1f).padding(start = 18.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                )
            }
            IceGroup(language.pick("身分", "身份")) {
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
            IceGroup(language.pick("性格與過往", "性格与过往")) {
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
            IceGroup(language.pick("說話的樣子", "说话的样子")) {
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
            IceGroup(language.pick("進階", "进阶")) {
                FieldBlock(
                    label = language.pick("額外指示", "额外指示"),
                    value = instructions,
                    onValueChange = { instructions = it },
                    placeholder = language.pick("給 AI 的系統級提示（選填）", "给 AI 的系统级提示（选填）"),
                    minLines = 2,
                )
            }
            Spacer(Modifier.height(8.dp))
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
    Column {
        FieldLabel(label, required, demoLabel.takeIf { exampleText != null }) { showExample = !showExample }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyMedium) },
            minLines = minLines,
            maxLines = if (minLines == 1) 1 else 8,
            shape = appFieldShape(), colors = appFieldColors(),
        )
        if (showExample && exampleText != null) Text(
            exampleText,
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
