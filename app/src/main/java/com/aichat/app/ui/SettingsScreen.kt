package com.aichat.app.ui

import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.aichat.app.network.ReasoningPolicy
import com.aichat.app.network.reasoningPolicy
import com.aichat.app.network.retiredModelNotice
import java.util.UUID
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

private val MonoLine = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 20.sp)

/** 設定＝控制面板：每一組控制各佔一格，開關與分段直接露在外面。 */
@Composable
internal fun SettingsScreen(viewModel: SettingsViewModel, onRootSelected: (Screen) -> Unit, settings: AppSettings, showBottomBar: Boolean = true) =
    WithDeck(showBottomBar, Screen.SETTINGS, settings.language, onRootSelected) {
        var language by remember(settings.language) { mutableStateOf(settings.language) }
        var dark by remember(settings.darkTheme) { mutableStateOf(settings.darkTheme) }
        val lang = settings.language
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { LargeTitleHeader(lang.pick("設定", "设置")) },
            bottomBar = {
                BottomActionBar {
                    PrimaryAction(lang.pick("套用設定", "应用设置"), { viewModel.saveAppearanceSettings(dark, language) }, Modifier.fillMaxWidth())
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
                Column(Modifier.padding(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 28.dp)) {
                    CutPanel(onClick = viewModel::openApiSettings, cut = 24.dp, line = MaterialTheme.colorScheme.outline, strip = MaterialTheme.colorScheme.primary, padding = PaddingValues(start = 20.dp, end = 16.dp, top = 20.dp, bottom = 20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Block(lang.pick("API 與端點", "API 与端点"), 22)
                                Spacer(Modifier.height(4.dp))
                                MonoText(
                                    if (settings.provider == Provider.CUSTOM) lang.pick("自訂端點", "自定义端点") else lang.pick("目前使用：", "当前使用：") + settings.provider.label,
                                    size = 14, color = MaterialTheme.colorScheme.primary, maxLines = 2,
                                )
                            }
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.padding(start = 12.dp).size(24.dp), tint = MaterialTheme.colorScheme.mark)
                        }
                    }
                    SectionTitle(lang.pick("語言", "语言"))
                    SegmentSwitch(AppLanguage.entries.map { it to it.label }, language, { language = it })
                    SectionTitle(lang.pick("畫面", "画面"))
                    CutPanel(cut = 16.dp, padding = PaddingValues(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 4.dp)) {
                        ToggleLine(lang.pick("深色模式", "深色模式"), lang.pick("App 自有主題切換", "App 自有主题切换"), dark) { dark = it }
                    }
                    Spacer(Modifier.height(24.dp))
                    Hairline()
                    Note(
                        lang.pick("API Key 使用 Android Keystore 保護。App 不會自動備份本機內容。", "API Key 使用 Android Keystore 保护。App 不会自动备份本机内容。"),
                        Modifier.padding(top = 14.dp),
                    )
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(language.pick("API 與端點", "API 与端点"), language, onBack) },
        bottomBar = {
            BottomActionBar {
                SecondaryAction(language.pick("新增自訂端點", "新增自定义端点"), { onEditCustom(UUID.randomUUID().toString()) }, Modifier.fillMaxWidth())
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
    LazyColumn(modifier, contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 16.dp, bottom = 24.dp)) {
        item {
            CutPanel(cut = 28.dp, line = MaterialTheme.colorScheme.outline, padding = PaddingValues(0.dp)) {
                Tag(language.pick("目前端點", "当前端点"), filled = true)
                Column(Modifier.padding(start = 18.dp, end = 20.dp, top = 16.dp, bottom = 18.dp)) {
                    Block(activeName, 28, maxLines = 2)
                    Spacer(Modifier.height(8.dp))
                    MonoText(
                        if (currentKeySaved) language.pick("API Key 已保存（不明文顯示）", "API Key 已保存（不明文显示）") else language.pick("尚未設定 Key", "尚未设定 Key"),
                        maxLines = 2, color = if (currentKeySaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.height(4.dp))
                    Note(language.pick("模型在聊天頁輸入列上方切換。", "模型在聊天页输入列上方切换。"))
                }
                TickRule(lead = 72.dp)
                Spacer(Modifier.height(4.dp))
            }
        }
        item { SectionTitle(language.pick("內建端點", "内置端点")) }
        items(Provider.entries.filter { it != Provider.CUSTOM }, key = { it.name }) { provider ->
            val keySaved = SecretStore.providerStorageKey(provider) in savedKeyIds
            val badge = when {
                settings.provider == provider -> EndpointBadge.CURRENT
                keySaved -> EndpointBadge.KEY_SAVED
                else -> EndpointBadge.NOT_SET
            }
            EndpointEntry(provider.label, provider.baseUrl, badge, language) { onEditBuiltIn(provider) }
        }
        item { SectionTitle(language.pick("自訂端點", "自定义端点")) }
        if (presets.isEmpty()) {
            item { Note(language.pick("尚無自訂端點。", "尚无自定义端点。"), Modifier.padding(vertical = 12.dp)) }
        }
        items(presets, key = { it.id }) { preset ->
            val badge = when {
                !preset.confirmed -> EndpointBadge.PENDING
                settings.provider == Provider.CUSTOM && preset.id == settings.endpointId -> EndpointBadge.CURRENT
                preset.baseUrl.startsWith("http://") -> EndpointBadge.HTTP
                SecretStore.customEndpointStorageKey(preset.storageId) in savedKeyIds -> EndpointBadge.KEY_SAVED
                else -> EndpointBadge.NOT_SET
            }
            EndpointEntry(preset.name, preset.baseUrl, badge, language) { onEditCustom(preset.id) }
        }
    }
}

@Composable
private fun EndpointEntry(title: String, detail: String, badge: EndpointBadge, language: AppLanguage, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val current = badge == EndpointBadge.CURRENT
    CutPanel(
        Modifier.padding(bottom = 6.dp), onClick = onClick, cut = 14.dp,
        strip = when (badge) {
            EndpointBadge.CURRENT -> scheme.acid
            EndpointBadge.HTTP, EndpointBadge.PENDING -> scheme.error
            EndpointBadge.KEY_SAVED -> scheme.primary
            EndpointBadge.NOT_SET -> scheme.outlineVariant
        },
        line = if (current) scheme.mark else scheme.outlineVariant,
        padding = PaddingValues(start = 18.dp, end = 14.dp, top = 13.dp, bottom = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Block(title, 17, Modifier.weight(1f), maxLines = 2)
            Spacer(Modifier.width(10.dp))
            Tag(
                when (badge) {
                    EndpointBadge.CURRENT -> language.pick("目前使用", "当前使用")
                    EndpointBadge.KEY_SAVED -> language.pick("Key 已保存", "Key 已保存")
                    EndpointBadge.NOT_SET -> language.pick("未設定", "未设定")
                    EndpointBadge.PENDING -> language.pick("待確認", "待确认")
                    EndpointBadge.HTTP -> "HTTP"
                },
                filled = current,
                tone = when (badge) {
                    EndpointBadge.HTTP, EndpointBadge.PENDING -> scheme.error
                    EndpointBadge.KEY_SAVED -> scheme.primary
                    else -> scheme.onSurfaceVariant
                },
            )
        }
        Text(detail, Modifier.padding(top = 3.dp), style = MonoLine, color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(provider.label, language, onBack) },
        bottomBar = {
            BottomActionBar {
                SecondaryAction(
                    language.pick("儲存", "保存"),
                    { viewModel.saveBuiltInEndpoint(provider, key, accountId, makeActive = false); key = "" },
                    Modifier.weight(1f), enabled = canSave,
                )
                PrimaryAction(
                    language.pick("設為目前使用", "设为当前使用"),
                    { viewModel.saveBuiltInEndpoint(provider, key, accountId, makeActive = true); key = "" },
                    Modifier.weight(1.4f), enabled = cloudflareReady && (key.isNotBlank() || hasSavedKey),
                )
            }
        },
    ) { padding ->
        FormColumn(padding) {
            Text(
                endpointUrl,
                Modifier.fillMaxWidth().cutPanel(MaterialTheme.colorScheme.primaryContainer, topEnd = 12.dp, strip = MaterialTheme.colorScheme.primary)
                    .padding(start = 16.dp, end = 18.dp, top = 12.dp, bottom = 12.dp),
                style = MonoLine, color = MaterialTheme.colorScheme.onBackground, maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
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
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(if (isExisting) language.pick("編輯自訂端點", "编辑自定义端点") else language.pick("新增自訂端點", "新增自定义端点"), language, onClose) },
        bottomBar = {
            BottomActionBar {
                SecondaryAction(
                    language.pick("儲存", "保存"),
                    { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, key, makeActive = false); key = "" },
                    Modifier.weight(1f), enabled = canSave,
                )
                PrimaryAction(
                    language.pick("設為目前使用", "设为当前使用"),
                    { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, key, makeActive = true); key = "" },
                    Modifier.weight(1.4f), enabled = canSave,
                )
            }
        },
    ) { padding ->
        FormColumn(padding) {
            if (preset != null && !preset.confirmed && initialBaseUrl.isNotBlank()) {
                CutPanel(line = MaterialTheme.colorScheme.error, padding = PaddingValues(0.dp)) {
                    Box(Modifier.fillMaxWidth().height(9.dp).hazard(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.surfaceContainer))
                    Text(
                        language.pick("確認舊金鑰的完整目的地", "确认旧密钥的完整目的地") + "\n$initialName\n$initialBaseUrl",
                        Modifier.padding(16.dp),
                        fontSize = 15.sp, lineHeight = 25.sp, color = MaterialTheme.colorScheme.onBackground,
                    )
                    Row(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PrimaryAction(
                            language.pick("確認並沿用", "确认并沿用"),
                            { viewModel.saveCustomEndpoint(preset, id, name, baseUrl, "", false, confirm = true) },
                            Modifier.weight(1f), enabled = baseUrl == initialBaseUrl && key.isEmpty(),
                        )
                        SecondaryAction(language.pick("稍後", "稍后"), onClose, Modifier.weight(1f))
                    }
                }
            }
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
            if (isExisting) {
                SecondaryAction(
                    language.pick("刪除此端點", "删除此端点"),
                    { viewModel.deleteCustomEndpoint(id); onClose() },
                    Modifier.fillMaxWidth(), danger = true,
                )
            }
        }
    }
}

@Composable
private fun FormColumn(padding: PaddingValues, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PageMargin, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        content = content,
    )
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
    LabeledField(label, required = required, hint = hint, action = trailingLink, onAction = onTrailingLink) {
        NeonField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder,
            singleLine = true,
            visualTransformation = visualTransformation,
        )
    }
}

/** 選擇模型：上方是思考模式分段，下方是等寬字的模型清單。 */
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { PageTopBar(language.pick("選擇模型", "选择模型"), language, onBack, actions = { BarAction(Icons.Default.Refresh, language.pick("重新載入", "重新载入"), viewModel::refreshModels) }) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = PageMargin)) {
                if (reasoningMode != null) {
                    SectionTitle(language.pick("思考模式", "思考模式"), badge = language.pick("僅在目前對話顯示", "仅在当前对话显示"))
                    MonoText(selected, Modifier.padding(bottom = 10.dp), size = 14, color = MaterialTheme.colorScheme.primary, maxLines = 2)
                    SegmentSwitch(
                        ReasoningMode.entries.map { mode ->
                            mode to when (mode) {
                                ReasoningMode.AUTO -> language.pick("自動", "自动")
                                ReasoningMode.ON -> language.pick("開啟", "开启")
                                ReasoningMode.OFF -> language.pick("關閉", "关闭")
                            }
                        },
                        reasoningMode,
                        onReasoningModeChange,
                        enabled = { policy.supports(it) },
                    )
                    if (policy !in setOf(ReasoningPolicy.OPENROUTER_COMPATIBLE, ReasoningPolicy.AGNES)) {
                        Note(policy.description(language), Modifier.padding(top = 10.dp))
                    }
                    if (!policy.supports(reasoningMode)) {
                        Note(
                            language.pick("目前儲存的模式不受支援，請改選可用模式後再生成。", "当前保存的模式不受支持，请改选可用模式后再生成。"),
                            Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                retiredNotice?.let { Note(it, Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.error) }
                NeonField(
                    query,
                    { query = it },
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    placeholder = language.pick("搜尋或輸入模型 ID", "搜索或输入模型 ID"),
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, language.pick("清除", "清除")) } },
                )
            }
            when {
                visibleModels.isNotEmpty() -> LazyColumn(contentPadding = PaddingValues(start = PageMargin, end = PageMargin, top = 12.dp, bottom = 24.dp)) {
                    items(visibleModels, key = { it.first }) { (model, isManual) ->
                        val current = model == selected
                        val scheme = MaterialTheme.colorScheme
                        CutPanel(
                            Modifier.padding(bottom = 4.dp), onClick = { viewModel.chooseModel(model) }, cut = 10.dp,
                            strip = if (current) scheme.acid else null, line = if (current) scheme.mark else scheme.outlineVariant,
                            padding = PaddingValues(start = 16.dp, end = 12.dp, top = 13.dp, bottom = 13.dp),
                        ) {
                            Row(Modifier.heightIn(min = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    if (isManual) language.pick("使用「$model」", "使用「$model」") else model,
                                    Modifier.weight(1f),
                                    fontFamily = Mono,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                                    color = scheme.onBackground,
                                )
                                if (current) Tag(language.pick("使用中", "使用中"), Modifier.padding(start = 10.dp), filled = true)
                            }
                            if (isManual) Note(language.pick("自訂模型 ID", "自定义模型 ID"))
                            retiredModelNotice(uiState.settings.provider, model, language)?.let {
                                Note(language.pick("供應商已公告退役", "供应商已公告退役"), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                loading -> Column(Modifier.fillMaxSize().padding(PageMargin), verticalArrangement = Arrangement.Center) {
                    LinearProgressIndicator(Modifier.fillMaxWidth().height(6.dp), trackColor = MaterialTheme.colorScheme.surfaceVariant, strokeCap = androidx.compose.ui.graphics.StrokeCap.Butt)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        language.pick("正在向供應商取得模型列表……", "正在向供应商取得模型列表……"),
                        fontSize = 16.sp, lineHeight = 25.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                models.isEmpty() -> EmptyState(language.pick("尚未取得模型", "尚未取得模型"), language.pick("輸入完整模型 ID，或重新載入清單。", "输入完整模型 ID，或重新载入列表。"))
                else -> EmptyState(language.pick("找不到符合的模型", "找不到符合的模型"), language.pick("可直接使用輸入的完整模型 ID。", "可直接使用输入的完整模型 ID。"))
            }
        }
    }
}
