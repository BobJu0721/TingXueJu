package com.aichat.app.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.LocalIndication
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aichat.app.*
import com.aichat.app.data.*
import com.aichat.app.network.ReasoningPolicy
import com.aichat.app.network.reasoningPolicy
import com.aichat.app.network.retiredModelNotice
import com.aichat.app.ui.theme.Hearth
import java.util.UUID

/** 設定：端點大磚在上，語言與深色模式是兩塊可直接按的磚，套用鈕固定在底部。 */
@Composable
internal fun SettingsScreen(viewModel: SettingsViewModel, onRootSelected: (Screen) -> Unit, settings: AppSettings, showBottomBar: Boolean = true) {
    var language by remember(settings.language) { mutableStateOf(settings.language) }
    var languageMenu by remember { mutableStateOf(false) }
    var dark by remember(settings.darkTheme) { mutableStateOf(settings.darkTheme) }
    val lang = settings.language
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { LargeTitleHeader(lang.pick("設定", "设置")) },
        bottomBar = {
            Column {
                BottomActionBar(root = true) {
                    PrimaryAction(
                        lang.pick("套用設定", "应用设置"), { viewModel.saveAppearanceSettings(dark, language) },
                        Modifier.weight(1f).heightIn(min = 60.dp), icon = Icons.Default.Check,
                    )
                }
                if (showBottomBar) RootBottomBar(Screen.SETTINGS, lang, onRootSelected)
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
            Tile(
                Modifier.fillMaxWidth().heightIn(min = 190.dp), iceTone(), viewModel::openApiSettings,
                padding = PaddingValues(22.dp), verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(Icons.Default.Link, null, Modifier.size(48.dp))
                Column(Modifier.padding(top = 24.dp)) {
                    HText(lang.pick("API 與端點", "API 与端点"), 28, weight = FontWeight.Black)
                    HText(
                        if (settings.provider == Provider.CUSTOM) lang.pick("自訂端點", "自定义端点") else lang.pick("目前使用：", "当前使用：") + settings.provider.label,
                        16, Modifier.padding(top = 2.dp), weight = FontWeight.Medium,
                    )
                }
            }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                Tile(
                    Modifier.weight(1f).fillMaxHeight().heightIn(min = 160.dp), butterTone(), { languageMenu = true },
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Icon(Icons.Default.Public, null, Modifier.size(36.dp))
                    Column(Modifier.padding(top = 20.dp)) {
                        HText(lang.pick("語言", "语言"), 15, weight = FontWeight.Bold)
                        HText(language.label, 21, weight = FontWeight.Black)
                    }
                }
                val darkTone = if (dark) inkTone() else plainTone()
                val darkFill by androidx.compose.animation.animateColorAsState(darkTone.container, tween(200), label = "fill")
                val source = remember { MutableInteractionSource() }
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .heightIn(min = 160.dp)
                        .sink(source)
                        .clip(Hearth.TileShape)
                        .background(darkFill)
                        .toggleable(dark, source, LocalIndication.current, role = Role.Switch) { dark = it }
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    SwapMark(dark) { Icon(if (it) Icons.Default.DarkMode else Icons.Default.LightMode, null, Modifier.size(36.dp), tint = if (it) inkTone().content else plainTone().content) }
                    Column(Modifier.padding(top = 20.dp)) {
                        HText(lang.pick("深色模式", "深色模式"), 15, weight = FontWeight.Bold, color = darkTone.content)
                        HText(if (dark) lang.pick("開啟", "开启") else lang.pick("關閉", "关闭"), 21, weight = FontWeight.Black, color = darkTone.content)
                    }
                }
            }
            HText(
                lang.pick("語言與深色模式按「套用設定」後生效。", "语言与深色模式按「应用设置」后生效。"), 14,
                Modifier.padding(horizontal = 4.dp), weight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground,
            )
            HText(
                lang.pick("API Key 使用 Android Keystore 保護。App 不會自動備份本機內容。", "API Key 使用 Android Keystore 保护。App 不会自动备份本机内容。"),
                13, Modifier.padding(horizontal = 4.dp), weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (languageMenu) {
        AppDialog({ languageMenu = false }, lang.pick("語言", "语言"), Icons.Default.Public) {
            AppLanguage.entries.forEach { option ->
                ChoiceTile(language == option, option.label, null, Modifier.fillMaxWidth(), container = MaterialTheme.colorScheme.surfaceVariant) {
                    language = option
                    languageMenu = false
                }
            }
        }
    }
}

@Composable
internal fun ApiSettingsScreen(
    viewModel: SettingsViewModel,
    language: AppLanguage,
    onBack: () -> Unit,
    onEditBuiltIn: (Provider) -> Unit,
    onEditCustom: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    val presets = uiState.customEndpointPresets
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { PageTopBar(language.pick("API 與端點", "API 与端点"), language, onBack) },
        bottomBar = {
            BottomActionBar {
                PrimaryAction(
                    language.pick("新增自訂端點", "新增自定义端点"), { onEditCustom(UUID.randomUUID().toString()) },
                    Modifier.weight(1f).heightIn(min = 60.dp), icon = Icons.Default.Add,
                )
            }
        },
    ) { padding ->
        ApiEndpointList(
            settings,
            presets,
            uiState.savedKeyIds,
            language,
            Modifier.fillMaxSize().padding(padding),
            onEditBuiltIn,
            onEditCustom,
        )
    }
}

private enum class EndpointBadge { CURRENT, KEY_SAVED, NOT_SET, HTTP, PENDING }

@Composable
private fun ApiEndpointList(
    settings: AppSettings,
    presets: List<CustomEndpointPreset>,
    savedKeyIds: Set<String>,
    language: AppLanguage,
    modifier: Modifier,
    onEditBuiltIn: (Provider) -> Unit,
    onEditCustom: (String) -> Unit,
) {
    val activeCustom = presets.firstOrNull { settings.provider == Provider.CUSTOM && it.id == settings.endpointId && it.confirmed }
    val activeName = if (settings.provider == Provider.CUSTOM) activeCustom?.name ?: language.pick("自訂端點", "自定义端点") else settings.provider.label
    val currentKeySaved = when (settings.provider) {
        Provider.CUSTOM -> activeCustom?.let { SecretStore.customEndpointStorageKey(it.storageId) in savedKeyIds } ?: false
        else -> SecretStore.providerStorageKey(settings.provider) in savedKeyIds
    }
    val providerRows = remember { Provider.entries.filter { it != Provider.CUSTOM }.chunked(2) }
    LazyColumn(
        modifier,
        contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
    ) {
        item {
            Tile(Modifier.fillMaxWidth(), inkTone(), padding = PaddingValues(22.dp)) {
                HText(language.pick("目前端點", "当前端点"), 14, weight = FontWeight.Bold)
                HText(activeName, 30, Modifier.padding(top = 4.dp, bottom = 18.dp), weight = FontWeight.Black, maxLines = 2)
                HText(
                    if (currentKeySaved) language.pick("API Key 已保存（不明文顯示）", "API Key 已保存（不明文显示）") else language.pick("尚未設定 Key", "尚未设定 Key"),
                    15, weight = FontWeight.Bold,
                )
                HText(language.pick("模型在聊天頁輸入列上方切換。", "模型在聊天页输入栏上方切换。"), 14, Modifier.padding(top = 2.dp), weight = FontWeight.Medium)
            }
        }
        item { SectionTitle(language.pick("內建端點", "内置端点")) }
        items(providerRows, key = { it.first().name }) { row ->
            ChoiceRow(row.size) { column, cell ->
                val provider = row[column]
                val keySaved = SecretStore.providerStorageKey(provider) in savedKeyIds
                val badge = when {
                    settings.provider == provider -> EndpointBadge.CURRENT
                    keySaved -> EndpointBadge.KEY_SAVED
                    else -> EndpointBadge.NOT_SET
                }
                EndpointTile(provider.label, provider.baseUrl, badge, language, cell) { onEditBuiltIn(provider) }
            }
        }
        item { SectionTitle(language.pick("自訂端點", "自定义端点")) }
        if (presets.isEmpty()) {
            item {
                HText(
                    language.pick("尚無自訂端點。", "尚无自定义端点。"), 15, Modifier.padding(horizontal = 4.dp),
                    weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(presets, key = { it.id }) { preset ->
            val badge = when {
                !preset.confirmed -> EndpointBadge.PENDING
                settings.provider == Provider.CUSTOM && preset.id == settings.endpointId -> EndpointBadge.CURRENT
                preset.baseUrl.startsWith("http://") -> EndpointBadge.HTTP
                SecretStore.customEndpointStorageKey(preset.storageId) in savedKeyIds -> EndpointBadge.KEY_SAVED
                else -> EndpointBadge.NOT_SET
            }
            EndpointTile(preset.name, preset.baseUrl, badge, language, Modifier.fillMaxWidth()) { onEditCustom(preset.id) }
        }
    }
}

@Composable
private fun EndpointTile(
    title: String,
    detail: String,
    badge: EndpointBadge,
    language: AppLanguage,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Tile(
        modifier.heightIn(min = 128.dp), if (badge == EndpointBadge.CURRENT) pineTone() else plainTone(), onClick,
        padding = PaddingValues(16.dp), verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            HText(title, 18, weight = FontWeight.Black, line = 1.3f, maxLines = 2)
            HText(detail, 12, Modifier.padding(top = 3.dp), weight = FontWeight.Medium, family = FontFamily.Monospace, maxLines = 1)
        }
        val tag = Modifier.padding(top = 14.dp)
        when (badge) {
            EndpointBadge.CURRENT -> Tag(language.pick("目前使用", "当前使用"), butterTone(), tag)
            EndpointBadge.KEY_SAVED -> Tag(language.pick("Key 已保存", "Key 已保存"), iceTone(), tag)
            EndpointBadge.NOT_SET -> Tag(language.pick("未設定", "未设定"), mutedTone(), tag)
            EndpointBadge.PENDING -> Tag(language.pick("待確認", "待确认"), butterTone(), tag)
            EndpointBadge.HTTP -> Tag("HTTP", butterTone(), tag)
        }
    }
}

@Composable
internal fun BuiltInEndpointScreen(
    viewModel: SettingsViewModel,
    provider: Provider,
    language: AppLanguage,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BuiltInEndpointDetail(
        provider,
        uiState.settings.cloudflareAccountId,
        SecretStore.providerStorageKey(provider) in uiState.savedKeyIds,
        viewModel,
        language,
        onBack,
    )
}

@Composable
internal fun CustomEndpointScreen(
    viewModel: SettingsViewModel,
    id: String,
    language: AppLanguage,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preset = uiState.customEndpointPresets.firstOrNull { it.id == id }
    CustomEndpointDetail(
        id = id,
        preset = preset,
        initialName = preset?.name.orEmpty(),
        initialBaseUrl = preset?.baseUrl.orEmpty(),
        isExisting = preset != null,
        hasSavedKey = preset?.confirmed == true && SecretStore.customEndpointStorageKey(preset.storageId) in uiState.savedKeyIds,
        viewModel = viewModel,
        language = language,
        onClose = onBack,
    )
}

/** 端點頁共用骨架：欄位在磚裡，「儲存／設為目前使用」固定在底部。 */
@Composable
private fun EndpointPage(
    title: String,
    language: AppLanguage,
    onBack: () -> Unit,
    canSave: Boolean,
    canActivate: Boolean,
    onSave: () -> Unit,
    onActivate: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = { PageTopBar(title, language, onBack) },
        bottomBar = {
            BottomActionBar {
                SecondaryAction(language.pick("儲存", "保存"), onSave, Modifier.weight(1f), enabled = canSave)
                PrimaryAction(language.pick("設為目前使用", "设为当前使用"), onActivate, Modifier.weight(1.6f), enabled = canActivate)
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
            content = content,
        )
    }
}

@Composable
private fun BuiltInEndpointDetail(
    provider: Provider,
    initialCloudflareAccountId: String,
    hasSavedKey: Boolean,
    viewModel: SettingsViewModel,
    language: AppLanguage,
    onBack: () -> Unit,
) {
    var key by remember(provider) { mutableStateOf("") }
    var accountId by remember(provider, initialCloudflareAccountId) { mutableStateOf(initialCloudflareAccountId) }
    var showKey by remember { mutableStateOf(false) }
    val cloudflareReady = provider != Provider.CLOUDFLARE || accountId.isNotBlank()
    val canSave = cloudflareReady && (key.isNotBlank() || (provider == Provider.CLOUDFLARE && hasSavedKey))
    val endpointUrl = if (provider == Provider.CLOUDFLARE) {
        provider.baseUrl.replace("{ACCOUNT_ID}", accountId.trim().ifBlank { "{ACCOUNT_ID}" })
    } else {
        provider.baseUrl
    }
    EndpointPage(
        provider.label, language, onBack,
        canSave = canSave,
        canActivate = cloudflareReady && (key.isNotBlank() || hasSavedKey),
        onSave = { viewModel.saveBuiltInEndpoint(provider, key, accountId, makeActive = false); key = "" },
        onActivate = { viewModel.saveBuiltInEndpoint(provider, key, accountId, makeActive = true); key = "" },
    ) {
        Tile(Modifier.fillMaxWidth(), iceTone()) {
            HText("Base URL", 14, weight = FontWeight.Bold)
            HText(endpointUrl, 15, Modifier.padding(top = 4.dp), weight = FontWeight.Medium, family = FontFamily.Monospace, maxLines = 3)
        }
        Tile(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (provider == Provider.CLOUDFLARE) {
                EndpointField(
                    label = "Account ID",
                    value = accountId,
                    onValueChange = { accountId = it },
                    placeholder = "Cloudflare Account ID",
                    required = true,
                )
            }
            EndpointField(
                label = "API Key",
                value = key,
                onValueChange = { key = it },
                placeholder = if (hasSavedKey) language.pick("已保存；留白可沿用", "已保存；留白可沿用") else language.pick("填入 API Key", "填入 API Key"),
                trailingLink = if (showKey) language.pick("隱藏", "隐藏") else language.pick("顯示", "显示"),
                onTrailingLink = { showKey = !showKey },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                hint = language.pick("金鑰只保存在你的裝置上，介面永不顯示明文。", "金钥只保存在你的装置上，界面永不显示明文。"),
            )
        }
    }
}

@Composable
private fun CustomEndpointDetail(
    preset: CustomEndpointPreset?,
    id: String,
    initialName: String,
    initialBaseUrl: String,
    isExisting: Boolean,
    hasSavedKey: Boolean,
    viewModel: SettingsViewModel,
    language: AppLanguage,
    onClose: () -> Unit,
) {
    var name by remember(id, initialName) { mutableStateOf(initialName) }
    var baseUrl by remember(id, initialBaseUrl) { mutableStateOf(initialBaseUrl) }
    var key by remember(id) { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    val canSave = name.isNotBlank() && baseUrl.isNotBlank() && (key.isNotBlank() || (isExisting && hasSavedKey && com.aichat.app.data.canonicalEndpoint(baseUrl) == initialBaseUrl))
    EndpointPage(
        if (isExisting) language.pick("編輯自訂端點", "编辑自定义端点") else language.pick("新增自訂端點", "新增自定义端点"), language, onClose,
        canSave = canSave,
        canActivate = canSave,
        onSave = { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, key, makeActive = false); key = "" },
        onActivate = { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, key, makeActive = true); key = "" },
    ) {
        if (preset != null && !preset.confirmed && initialBaseUrl.isNotBlank()) {
            Tile(Modifier.fillMaxWidth(), butterTone(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HText(language.pick("確認舊金鑰的完整目的地", "确认旧密钥的完整目的地"), 19, weight = FontWeight.Black)
                HText("$initialName\n$initialBaseUrl", 15, weight = FontWeight.Medium)
                Row(horizontalArrangement = Arrangement.spacedBy(Hearth.Gap)) {
                    SecondaryAction(language.pick("稍後", "稍后"), onClose, Modifier.weight(1f))
                    PrimaryAction(
                        language.pick("確認並沿用", "确认并沿用"),
                        { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, "", false, confirm = true) },
                        Modifier.weight(1.4f),
                        enabled = baseUrl == initialBaseUrl && key.isEmpty(),
                    )
                }
            }
        }
        Tile(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            EndpointField(
                label = language.pick("端點名稱", "端点名称"),
                value = name,
                onValueChange = { name = it },
                placeholder = language.pick("例如：我的 Proxy", "例如：我的 Proxy"),
                required = true,
            )
            EndpointField(
                label = "Base URL",
                value = baseUrl,
                onValueChange = { baseUrl = it },
                placeholder = "https://…",
                required = true,
                hint = language.pick("自訂 HTTP 端點以明文發送請求，請確認您信任該位址。", "自定义 HTTP 端点以明文发送请求，请确认您信任该位址。"),
            )
            EndpointField(
                label = "API Key",
                value = key,
                onValueChange = { key = it },
                placeholder = if (hasSavedKey) language.pick("已保存；留白可沿用", "已保存；留白可沿用") else language.pick("貼上金鑰（僅保存在本機）", "贴上金钥（仅保存在本机）"),
                trailingLink = if (showKey) language.pick("隱藏", "隐藏") else language.pick("顯示", "显示"),
                onTrailingLink = { showKey = !showKey },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                hint = language.pick("金鑰只保存在你的裝置上，介面永不顯示明文。", "金钥只保存在你的装置上，界面永不显示明文。"),
            )
        }
        if (isExisting) {
            SecondaryAction(
                language.pick("刪除此端點", "删除此端点"), { viewModel.deleteCustomEndpoint(id); onClose() },
                Modifier.fillMaxWidth(), danger = true, icon = Icons.Default.Delete,
            )
        }
    }
}

@Composable
private fun EndpointField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    required: Boolean = false,
    hint: String? = null,
    trailingLink: String? = null,
    onTrailingLink: (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    Column {
        FieldLabel(label, required, trailingLink, onTrailingLink)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { HText(placeholder, 15, weight = FontWeight.Normal, maxLines = 1) },
            singleLine = true,
            shape = appFieldShape(),
            visualTransformation = visualTransformation, colors = appFieldColors(),
        )
        hint?.let { HText(it, 13, Modifier.padding(top = 6.dp), weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

/** 選模型：清單在上，搜尋與輸入模型 ID 的欄位固定在底部。 */
@Composable
internal fun ModelsScreen(
    viewModel: SettingsViewModel,
    selected: String,
    reasoningMode: ReasoningMode?,
    language: AppLanguage,
    onReasoningModeChange: (ReasoningMode) -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val models = uiState.models
    val loading = uiState.isLoadingModels
    val policy = reasoningPolicy(uiState.settings.provider, selected)
    val retiredNotice = retiredModelNotice(uiState.settings.provider, selected, language)
    var query by remember { mutableStateOf("") }
    val filtered = remember(models, query) { filterModels(models, query) }
    val manualModel = remember(models, query) { manualModelCandidate(models, query) }
    val visibleModels = remember(filtered, manualModel) {
        buildList {
            manualModel?.let { add(it to true) }
            filtered.forEach { add(it to false) }
        }
    }
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            PageTopBar(language.pick("選擇模型", "选择模型"), language, onBack, subtitle = selected,
                actions = { BarAction(Icons.Default.Refresh, language.pick("重新載入", "重新载入"), viewModel::refreshModels) })
        },
        bottomBar = {
            BottomActionBar {
                OutlinedTextField(
                    query,
                    { query = it },
                    Modifier.weight(1f).heightIn(min = 60.dp),
                    placeholder = { HText(language.pick("搜尋或輸入模型 ID", "搜索或输入模型 ID"), 16, weight = FontWeight.Medium, maxLines = 1) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, language.pick("清除", "清除")) } },
                    shape = appFieldShape(), colors = appFieldColors(MaterialTheme.colorScheme.surface),
                )
            }
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = Hearth.Edge, top = 4.dp, end = Hearth.Edge, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(Hearth.Gap),
        ) {
            if (reasoningMode != null) item(key = "reasoning-mode-panel") {
                Tile(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        HText(language.pick("思考模式", "思考模式"), 20, weight = FontWeight.Black)
                        HText(language.pick("僅在目前對話顯示", "仅在当前对话显示"), 13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReasoningMode.entries.forEach { mode ->
                            val modeSelected = reasoningMode == mode
                            val modeEnabled = policy.supports(mode)
                            val tone = if (modeSelected) pineTone() else mutedTone()
                            Box(
                                Modifier
                                    .weight(1f)
                                    .heightIn(min = 60.dp)
                                    .clip(Hearth.BlockShape)
                                    .background(tone.container)
                                    .selectable(modeSelected, enabled = modeEnabled, role = Role.RadioButton) { onReasoningModeChange(mode) }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                HText(
                                    when (mode) {
                                        ReasoningMode.AUTO -> language.pick("自動", "自动")
                                        ReasoningMode.ON -> language.pick("開啟", "开启")
                                        ReasoningMode.OFF -> language.pick("關閉", "关闭")
                                    },
                                    18, color = if (modeEnabled) tone.content else tone.content.copy(alpha = 0.38f), align = TextAlign.Center, maxLines = 1,
                                )
                            }
                        }
                    }
                    if (policy !in setOf(ReasoningPolicy.OPENROUTER_COMPATIBLE, ReasoningPolicy.AGNES)) {
                        HText(policy.description(language), 13, weight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (!policy.supports(reasoningMode)) {
                        HText(language.pick("目前儲存的模式不受支援，請改選可用模式後再生成。", "当前保存的模式不受支持，请改选可用模式后再生成。"), 14,
                            color = MaterialTheme.colorScheme.error)
                    }
                }
            }
            retiredNotice?.let { notice ->
                item(key = "retired-model-notice") {
                    Tile(Modifier.fillMaxWidth(), MaterialTheme.colorScheme.run { Tone(errorContainer, onErrorContainer) }, shape = Hearth.BlockShape) { HText(notice, 14) }
                }
            }
            when {
                visibleModels.isNotEmpty() -> itemsIndexed(visibleModels, key = { _, item -> "model:${item.first}" }) { _, (model, isManual) ->
                    ModelTile(
                        model, isManual, model == selected,
                        retired = retiredModelNotice(uiState.settings.provider, model, language) != null,
                        language = language,
                    ) { viewModel.chooseModel(model) }
                }
                loading -> item(key = "models-loading") {
                    Tile(Modifier.fillMaxWidth(), iceTone(), padding = PaddingValues(24.dp)) {
                        CircularProgressIndicator(Modifier.size(40.dp), color = LocalContentColor.current, strokeWidth = 5.dp)
                        HText(language.pick("正在向供應商取得模型列表……", "正在向供应商取得模型列表……"), 20, Modifier.padding(top = 24.dp), weight = FontWeight.Black)
                    }
                }
                models.isEmpty() -> item(key = "models-empty") {
                    ModelsHint(language.pick("尚未取得模型", "尚未取得模型"), language.pick("輸入完整模型 ID，或重新載入清單。", "输入完整模型 ID，或重新载入列表。"))
                }
                else -> item(key = "models-no-match") {
                    ModelsHint(language.pick("找不到符合的模型", "找不到符合的模型"), language.pick("可直接使用輸入的完整模型 ID。", "可直接使用输入的完整模型 ID。"))
                }
            }
        }
    }
}

@Composable
private fun ModelsHint(title: String, detail: String) = Tile(Modifier.fillMaxWidth(), iceTone(), padding = PaddingValues(24.dp)) {
    HText(title, 26, weight = FontWeight.Black)
    HText(detail, 16, Modifier.padding(top = 6.dp), weight = FontWeight.Medium)
}

@Composable
private fun ModelTile(model: String, isManual: Boolean, isSelected: Boolean, retired: Boolean, language: AppLanguage, onClick: () -> Unit) {
    val tone = when {
        isSelected -> pineTone()
        isManual -> butterTone()
        else -> plainTone()
    }
    Tile(Modifier.fillMaxWidth(), tone, onClick, shape = Hearth.BlockShape, padding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)) {
        HText(if (isManual) language.pick("使用「$model」", "使用「$model」") else model, 16)
        if (isManual) HText(language.pick("自訂模型 ID", "自定义模型 ID"), 13, weight = FontWeight.Medium)
        if (isSelected || retired) Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (isSelected) Tag(language.pick("使用中", "使用中"), butterTone())
            if (retired) Tag(language.pick("供應商已公告退役", "供应商已公告退役"), MaterialTheme.colorScheme.run { Tone(errorContainer, onErrorContainer) })
        }
    }
}
